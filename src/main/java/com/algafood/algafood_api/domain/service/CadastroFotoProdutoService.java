package com.algafood.algafood_api.domain.service;

import java.io.InputStream;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import com.algafood.algafood_api.domain.exception.FotoProdutoNaoEncontradaException;
import com.algafood.algafood_api.domain.model.FotoProduto;
import com.algafood.algafood_api.domain.model.Produto;
import com.algafood.algafood_api.domain.repository.FotoProdutoRepository;
import com.algafood.algafood_api.domain.repository.ProdutoRepository;
import com.algafood.algafood_api.domain.service.FotoStorageService.NovaFoto;

@Service
public class CadastroFotoProdutoService {

    private final ProdutoRepository produtoRepository;
    private final FotoProdutoRepository fotoProdutoRepository;
    private final FotoStorageService fotoStorageService;
    private final EntityManager manager;

    @Autowired
    public CadastroFotoProdutoService(ProdutoRepository produtoRepository,
                                      FotoProdutoRepository fotoProdutoRepository,
                                      FotoStorageService fotoStorageService,
                                      EntityManager manager) {
        this.produtoRepository = produtoRepository;
        this.fotoProdutoRepository = fotoProdutoRepository;
        this.fotoStorageService = fotoStorageService;
        this.manager = manager;
    }

    public FotoProduto buscarOuFalhar(Long restauranteId, Long produtoId) {
        return fotoProdutoRepository.findByRestauranteIdAndProdutoId(restauranteId, produtoId)
                .orElseThrow(() -> new FotoProdutoNaoEncontradaException(restauranteId, produtoId));
    }

    @Transactional
    public FotoProduto salvar(FotoProduto novaFoto, InputStream dadosArquivo) {
        Assert.notNull(novaFoto, "novaFoto não pode ser null");
        Assert.notNull(novaFoto.getProduto(), "produto da foto não pode ser null");

        Long produtoId = novaFoto.getProduto().getId();
        Long restauranteId = novaFoto.getProduto().getRestaurante() != null
                ? novaFoto.getProduto().getRestaurante().getId()
                : null;

        Optional<FotoProduto> fotoExistenteOpt = fotoProdutoRepository.findByRestauranteIdAndProdutoId(restauranteId, produtoId);
        String nomeArquivoAntigo = null;

        if (fotoExistenteOpt.isPresent()) {
            FotoProduto fotoExistente = fotoExistenteOpt.get();
            nomeArquivoAntigo = fotoExistente.getNomeArquivo();
            
            // 🚨 AJUSTE FINAL CRÍTICO: Desvincula a Foto do Produto (lado pai)
            // Isso garante que o Hibernate não mantenha a relação em cache durante o DELETE/INSERT subsequente.
            if (fotoExistente.getProduto() != null) {
                fotoExistente.getProduto().setFoto(null); 
            }
            
            // 1) DELETE
            fotoProdutoRepository.delete(fotoExistente);
            
            // 2) 💥 FLUSH: Força o DELETE a ir para o banco AGORA, liberando o ID/Índice.
            fotoProdutoRepository.flush();
            
            // 3) 🎯 CLEAR: Remove a entidade antiga do Persistence Context (essencial para @MapsId)
            manager.clear(); 
        }

        // ALTERAÇÃO DE VOLTA: É mais seguro buscar o Produto corretamente antes de usar.
        // O ideal seria usar findById() aqui para garantir que não pega uma referência suja, 
        // mas vamos manter getReferenceById() e confiar no clear() anterior.
        Produto produtoRef = produtoRepository.getReferenceById(produtoId); 

        // 4) Cria nova instância para garantir que o objeto não está atrelado ao contexto antigo
        FotoProduto fotoParaSalvar = new FotoProduto();
        
        // 💥 AJUSTE CRÍTICO 1: Garante que o ID da nova entidade é nulo para forçar o INSERT
        fotoParaSalvar.setId(null); 
        
        fotoParaSalvar.setProduto(produtoRef);
        fotoParaSalvar.setNomeArquivo(novaFoto.getNomeArquivo());
        fotoParaSalvar.setDescricao(novaFoto.getDescricao());
        fotoParaSalvar.setContentType(novaFoto.getContentType());
        fotoParaSalvar.setTamanho(novaFoto.getTamanho());
        // O ID será setado pelo @MapsId a partir de produtoRef no momento do save.

        // 5) Persiste (INSERT)
        fotoParaSalvar = fotoProdutoRepository.save(fotoParaSalvar);
        fotoProdutoRepository.flush();
        
        // 🚨 AJUSTE CRÍTICO 2: DESANEXA a nova foto do contexto após o save/flush.
        // Isso resolve problemas de concorrência em testes com @MapsId e H2.
        manager.detach(fotoParaSalvar);

        // 6) Grava no storage
        NovaFoto novaFotoStorage = NovaFoto.builder()
                .nomeArquivo(fotoParaSalvar.getNomeArquivo())
                .contentType(fotoParaSalvar.getContentType())
                .inputStream(dadosArquivo)
                .build();

        // Se houver uma foto antiga, substitua (e delete no storage)
        fotoStorageService.substituir(nomeArquivoAntigo, novaFotoStorage);

        return fotoParaSalvar;
    }

    @Transactional
    public void excluir(Long restauranteId, Long produtoId) {
        FotoProduto foto = buscarOuFalhar(restauranteId, produtoId);
        String nomeArquivo = foto.getNomeArquivo();
        
        // 🚨 AJUSTE: Também desvincula a foto ao excluir para garantir limpeza total
        if (foto.getProduto() != null) {
            foto.getProduto().setFoto(null); 
        }
        
        fotoProdutoRepository.delete(foto);
        fotoProdutoRepository.flush();
        fotoStorageService.remover(nomeArquivo);
    }
}