package com.algafood.algafood_api.api.controller;

import com.algafood.algafood_api.api.openapi.model.ProblemModelOpenApi;
import java.io.InputStream;
import java.util.UUID; 

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders; 
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping; // Adicionado para o método DELETE
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus; // Adicionado para o @ResponseStatus
import org.springframework.web.bind.annotation.RestController;

import com.algafood.algafood_api.api.model.input.FotoProdutoInput;
import com.algafood.algafood_api.domain.exception.EntidadeNaoEncontradaException;
import com.algafood.algafood_api.domain.model.FotoProduto;
import com.algafood.algafood_api.domain.model.Produto;
import com.algafood.algafood_api.domain.service.CadastroFotoProdutoService;
import com.algafood.algafood_api.domain.service.CadastroProdutoService;
import com.algafood.algafood_api.domain.service.FotoStorageService;
import com.algafood.algafood_api.domain.service.FotoStorageService.FotoRecuperada; 

import jakarta.validation.Valid;

@RestController
@RequestMapping("/restaurantes/{restauranteId}/produtos/{produtoId}/foto")
public class RestauranteProdutoFotoController {

    @Autowired
    private CadastroProdutoService cadastroProduto;

    @Autowired
    private CadastroFotoProdutoService cadastroFotoProduto;

    @Autowired
    private FotoStorageService fotoStorageService;

    // ----------------------------------------------------------------
    // --- 1. MÉTODO PUT: UPLOAD DE FOTO ---
    // ----------------------------------------------------------------
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void atualizarFoto(@PathVariable Long restauranteId,
                              @PathVariable Long produtoId,
                              @Valid FotoProdutoInput fotoProdutoInput) throws Exception {

        Produto produto = cadastroProduto.buscarOuFalhar(restauranteId, produtoId);

        var arquivo = fotoProdutoInput.getArquivo();

        FotoProduto foto = new FotoProduto();
        foto.setId(produto.getId());
        foto.setProduto(produto);

        // Gera o nome do arquivo com UUID para evitar colisões
        String nomeArquivo = UUID.randomUUID().toString() + "_" + arquivo.getOriginalFilename();
        foto.setNomeArquivo(nomeArquivo);

        foto.setContentType(arquivo.getContentType());
        foto.setTamanho(arquivo.getSize());
        foto.setDescricao(fotoProdutoInput.getDescricao());

        InputStream dadosArquivo = arquivo.getInputStream();

        cadastroFotoProduto.salvar(foto, dadosArquivo);
    }

    // ----------------------------------------------------------------
    // --- 2. MÉTODO GET: DOWNLOAD DE FOTO ---
    // ----------------------------------------------------------------
    @GetMapping(produces = MediaType.ALL_VALUE)
    public ResponseEntity<?> buscar(@PathVariable Long restauranteId,
                                     @PathVariable Long produtoId) {
        try {
            FotoProduto fotoProduto = cadastroFotoProduto.buscarOuFalhar(restauranteId, produtoId);
            FotoRecuperada fotoRecuperada = fotoStorageService.recuperar(fotoProduto.getNomeArquivo());

            if (fotoRecuperada.temUrl()) {
                // Redireciona para URL externa (S3, etc.)
                return ResponseEntity
                        .status(HttpStatus.FOUND)
                        .header(HttpHeaders.LOCATION, fotoRecuperada.getUrl())
                        .build();
            } else if (fotoRecuperada.temInputStream()) {
                // Retorna como InputStreamResource (Storage Local)
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(fotoProduto.getContentType()))
                        .body(new InputStreamResource(fotoRecuperada.getInputStream()));
            } else {
                return ResponseEntity.notFound().build();
            }

        } catch (EntidadeNaoEncontradaException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // ----------------------------------------------------------------
    // 🚀 --- 3. MÉTODO DELETE: EXCLUSÃO DA FOTO --- (NOVO)
    // ----------------------------------------------------------------
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT) // Retorna 204
    public void excluir(@PathVariable Long restauranteId, 
                        @PathVariable Long produtoId) {
        
        // Delega a responsabilidade de exclusão (metadados e arquivo físico) para o Service
        cadastroFotoProduto.excluir(restauranteId, produtoId);
    }
}