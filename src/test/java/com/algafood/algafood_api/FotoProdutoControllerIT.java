package com.algafood.algafood_api;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.algafood.algafood_api.config.TestSecurityConfig;
import com.algafood.algafood_api.domain.model.Cozinha;
import com.algafood.algafood_api.domain.model.Produto;
import com.algafood.algafood_api.domain.model.Restaurante;
import com.algafood.algafood_api.domain.model.FotoProduto;
import com.algafood.algafood_api.domain.repository.CozinhaRepository;
import com.algafood.algafood_api.domain.repository.ProdutoRepository;
import com.algafood.algafood_api.domain.repository.RestauranteRepository;
import com.algafood.algafood_api.domain.service.CadastroFotoProdutoService;
import com.algafood.algafood_api.domain.service.FotoStorageService;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@TestPropertySource(
    locations = "/application-test.properties",
    properties = "spring.h2.console.enabled=true"
)
@Import(TestSecurityConfig.class)
public class FotoProdutoControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CadastroFotoProdutoService cadastroFotoProdutoService;

    @Autowired
    private FotoStorageService fotoStorageService;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private RestauranteRepository restauranteRepository;

    @Autowired
    private CozinhaRepository cozinhaRepository;

    @Value("${algafood.storage.local.diretorio-fotos}")
    private String diretorioFotos;

    private final String ENDPOINT = "/restaurantes/{restauranteId}/produtos/{produtoId}/foto";
    private final String AUTH = "Basic YWRtaW46YWRtaW5wYXNz"; // admin:adminpass

    private MockMultipartFile fotoInicial;
    private MockMultipartFile fotoSubstituta;
    private Path diretorioFotosTest;

    private Long restauranteId;
    private Long produtoId;

    @BeforeEach
    public void setup() throws IOException {
        prepararArquivosDeTeste();
        limparDiretorioDeStorage();
        removerFotoDoProduto();
        criarEntidadesParaTeste();
    }

    private void prepararArquivosDeTeste() throws IOException {
        byte[] content1 = new byte[1024]; // 1KB
        byte[] content2 = new byte[2048]; // 2KB

        for (int i = 0; i < content1.length; i++) {
            content1[i] = (byte) (i % 256);
        }
        for (int i = 0; i < content2.length; i++) {
            content2[i] = (byte) ((i * 2) % 256);
        }

        fotoInicial = new MockMultipartFile(
            "arquivo",
            "foto-inicial.jpg",
            MediaType.IMAGE_JPEG_VALUE,
            content1
        );

        fotoSubstituta = new MockMultipartFile(
            "arquivo",
            "foto-substituta.jpg",
            MediaType.IMAGE_JPEG_VALUE,
            content2
        );

        this.diretorioFotosTest = Paths.get(diretorioFotos);
    }

    private void limparDiretorioDeStorage() throws IOException {
        if (Files.exists(diretorioFotosTest)) {
            Files.walk(diretorioFotosTest)
                .filter(Files::isRegularFile)
                .forEach(path -> {
                    try {
                        Files.delete(path);
                    } catch (IOException e) {
                        throw new RuntimeException("Erro ao limpar diretório de teste", e);
                    }
                });
        } else {
            Files.createDirectories(diretorioFotosTest);
        }
    }

    private void removerFotoDoProduto() {
        if (restauranteId != null && produtoId != null)
            try {
                cadastroFotoProdutoService.excluir(restauranteId, produtoId);
            } catch (Exception e) {
                // OK se não existir
            }
    }

    private void criarEntidadesParaTeste() {
        Cozinha cozinha = cozinhaRepository.findAll().stream().findFirst().orElseGet(() -> {
            Cozinha novaCozinha = new Cozinha();
            novaCozinha.setNome("Teste");
            return cozinhaRepository.save(novaCozinha);
        });

        Restaurante restaurante = restauranteRepository.findAll().stream().findFirst().orElseGet(() -> {
            Restaurante novoRestaurante = new Restaurante();
            novoRestaurante.setNome("Restaurante Teste");
            novoRestaurante.setTaxaFrete(BigDecimal.valueOf(10.0));
            novoRestaurante.setCozinha(cozinha);
            novoRestaurante.setAtivo(true);
            novoRestaurante.setAberto(true);
            return restauranteRepository.save(novoRestaurante);
        });

        Produto produto = produtoRepository.findTodosByRestaurante(restaurante).stream().findFirst().orElseGet(() -> {
            Produto novoProduto = new Produto();
            novoProduto.setNome("Produto Teste");
            novoProduto.setDescricao("Descrição Teste");
            novoProduto.setPreco(BigDecimal.valueOf(17.99));
            novoProduto.setRestaurante(restaurante);
            novoProduto.setAtivo(true);
            return produtoRepository.save(novoProduto);
        });

        // Salva os IDs para uso nos testes
        restauranteId = restaurante.getId();
        produtoId = produto.getId();
    }

    @Test
    public void deveSubstituirFotoEApagarAntiga() throws Exception {
        // UPLOAD INICIAL (usando PUT)
        mockMvc.perform(MockMvcRequestBuilders.multipart(HttpMethod.PUT, ENDPOINT, restauranteId, produtoId)
                .file(fotoInicial)
                .param("descricao", "Foto inicial para teste de replace")
                .header("Authorization", AUTH))
            .andExpect(status().isOk());

        FotoProduto fotoProdutoInicial = cadastroFotoProdutoService.buscarOuFalhar(restauranteId, produtoId);
        String nomeArquivoAntigo = fotoProdutoInicial.getNomeArquivo();

        Path pathArquivoAntigo = diretorioFotosTest.resolve(nomeArquivoAntigo);

        // 🚨 VERIFICAÇÃO CRÍTICA: O arquivo DEVE existir após o primeiro upload.
        assertTrue(Files.exists(pathArquivoAntigo),
            "❌ O arquivo inicial DEVERIA existir no disco: " + pathArquivoAntigo);

        // ⏱️ AJUSTE CRÍTICO: Pausa para dar tempo ao H2 liberar o índice UNIQUE.
        // A pausa de 500ms foi substituída por 1000ms e protegida por try-catch.
        try {
            Thread.sleep(1000); 
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // UPLOAD DE SUBSTITUIÇÃO (usando PUT)
        mockMvc.perform(MockMvcRequestBuilders.multipart(HttpMethod.PUT, ENDPOINT, restauranteId, produtoId)
                .file(fotoSubstituta)
                .param("descricao", "Foto substituta")
                .header("Authorization", AUTH))
            .andExpect(status().isOk());

        FotoProduto fotoProdutoNova = cadastroFotoProdutoService.buscarOuFalhar(restauranteId, produtoId);
        String nomeArquivoNovo = fotoProdutoNova.getNomeArquivo();
        Path pathArquivoNovo = diretorioFotosTest.resolve(nomeArquivoNovo);

        assertNotEquals(nomeArquivoAntigo, nomeArquivoNovo,
            "❌ O nome do arquivo no banco DEVE ter sido atualizado");

        assertTrue(Files.exists(pathArquivoNovo),
            "❌ O novo arquivo DEVERIA existir no disco: " + pathArquivoNovo);

        // 🚨 VERIFICAÇÃO CRÍTICA: O arquivo antigo DEVE ter sido apagado.
        assertFalse(Files.exists(pathArquivoAntigo),
            "❌ O arquivo antigo DEVERIA ter sido excluído do disco: " + pathArquivoAntigo);

        assertEquals(fotoSubstituta.getSize(), fotoProdutoNova.getTamanho(),
            "❌ O tamanho da foto no DB deveria ser o do novo arquivo");
    }

    @Test
    public void deveRetornar404AoBuscarFotoInexistente() throws Exception {
        mockMvc.perform(get(ENDPOINT, restauranteId, produtoId)
                .header("Authorization", AUTH)
                .accept(MediaType.IMAGE_JPEG))
            .andExpect(status().isNotFound());
    }

    @Test
    public void deveRetornar200EFotoAoBuscarFotoExistente() throws Exception {
        // UPLOAD usando PUT
        mockMvc.perform(MockMvcRequestBuilders.multipart(HttpMethod.PUT, ENDPOINT, restauranteId, produtoId)
                .file(fotoInicial)
                .param("descricao", "Foto de teste para busca")
                .header("Authorization", AUTH))
            .andExpect(status().isOk());

        MvcResult result = mockMvc.perform(get(ENDPOINT, restauranteId, produtoId)
                .header("Authorization", AUTH)
                .accept(MediaType.IMAGE_JPEG))
            .andExpect(status().isOk())
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .contentType(MediaType.IMAGE_JPEG))
            .andReturn();

        byte[] conteudoRetornado = result.getResponse().getContentAsByteArray();
        assertNotNull(conteudoRetornado, "❌ O conteúdo da foto não deveria ser nulo");
        assertEquals(fotoInicial.getSize(), conteudoRetornado.length,
            "❌ O tamanho da foto retornada deveria ser igual ao arquivo enviado");
    }
}