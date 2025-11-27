package com.algafood.algafood_api.domain.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.algafood.algafood_api.domain.repository.FotoProdutoRepository;

@Service
public class FotoProdutoRemocaoService {
    
    private final FotoProdutoRepository fotoProdutoRepository;
    private final FotoStorageService fotoStorageService;

    public FotoProdutoRemocaoService(FotoProdutoRepository fotoProdutoRepository,
                                     FotoStorageService fotoStorageService) {
        this.fotoProdutoRepository = fotoProdutoRepository;
        this.fotoStorageService = fotoStorageService;
    }

    // ⚠️ CRÍTICO: Inicia uma transação nova e separa a exclusão pelo ID.
    @Transactional(propagation = Propagation.REQUIRES_NEW) 
    public void deletar(Long produtoId, String nomeArquivo) { // 👈 Mudança: aceita o ID
        // 1. Exclui diretamente o registro do banco de dados pelo ID (chave primária).
        fotoProdutoRepository.deleteById(produtoId);
        
        // 2. Remoção do arquivo físico
        fotoStorageService.remover(nomeArquivo);
    }
}