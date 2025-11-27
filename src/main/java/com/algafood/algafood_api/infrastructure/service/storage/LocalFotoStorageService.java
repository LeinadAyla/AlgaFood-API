package com.algafood.algafood_api.infrastructure.service.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.algafood.algafood_api.domain.service.FotoStorageService;
import com.algafood.algafood_api.domain.service.FotoStorageService.NovaFoto;
import com.algafood.algafood_api.domain.service.FotoStorageService.FotoRecuperada;

/**
 * Implementação local do storage que implementa corretamente FotoRecuperada.
 */
@Component
public class LocalFotoStorageService implements FotoStorageService {

    private static final Logger logger = LoggerFactory.getLogger(LocalFotoStorageService.class);

    private final Path diretorioFotos;

    public LocalFotoStorageService(@Value("${algafood.storage.local.diretorio-fotos:./fotos}") String diretorio) {
        this.diretorioFotos = Paths.get(diretorio).toAbsolutePath().normalize();
        logger.info("LocalFotoStorageService inicializado. diretorioFotos={}", this.diretorioFotos);
    }

    @Override
    public void armazenar(NovaFoto novaFoto) {
        String nome = novaFoto.getNomeArquivo();
        logger.debug("Armazenando arquivo: {}", nome);
        try (InputStream is = novaFoto.getInputStream()) {
            Path arquivo = diretorioFotos.resolve(sanitize(nome));
            Files.createDirectories(arquivo.getParent());
            Files.copy(is, arquivo, StandardCopyOption.REPLACE_EXISTING);
            logger.info("Arquivo armazenado com sucesso: {}", arquivo);
        } catch (IOException | InvalidPathException e) {
            logger.error("Erro ao armazenar arquivo {}", nome, e);
            throw new StorageException("Não foi possível armazenar o arquivo: " + nome, e);
        }
    }

    @Override
    public void substituir(String nomeArquivoExistente, NovaFoto novaFoto) {
        logger.debug("Substituir: novo='{}' antigo='{}'", novaFoto.getNomeArquivo(), nomeArquivoExistente);
        // primeiro salva o novo
        armazenar(novaFoto);

        // depois tenta remover o antigo
        if (StringUtils.hasText(nomeArquivoExistente)) {
            try {
                boolean removed = removerInterno(nomeArquivoExistente);
                if (removed) {
                    logger.info("Arquivo antigo removido com sucesso: {}", nomeArquivoExistente);
                } else {
                    logger.warn("Arquivo antigo não encontrado para remoção: {}", nomeArquivoExistente);
                }
            } catch (StorageException e) {
                // Não é um erro fatal se falhar a remoção do arquivo antigo (a nova foto já está salva)
                logger.error("Falha ao remover arquivo antigo '{}'. Ignorando para não interromper a substituição.", nomeArquivoExistente, e);
                // **Opcional:** Removendo 'throw e' para permitir que a substituição termine
                // Se o seu teste espera que a exceção seja propagada, mantenha o 'throw', mas o log sugere ignorar.
            }
        }
    }

    @Override
    public void remover(String nomeArquivo) {
        logger.debug("Remover chamado para: {}", nomeArquivo);
        boolean removed = removerInterno(nomeArquivo);
        if (removed) {
            logger.info("Arquivo removido: {}", nomeArquivo);
        } else {
            logger.warn("Arquivo não encontrado ao tentar remover: {}", nomeArquivo);
        }
    }

    /**
     * Implementação interna de remoção que retorna true se excluiu, false se não existia.
     */
    private boolean removerInterno(String nomeArquivo) {
        try {
            Path arquivo = diretorioFotos.resolve(sanitize(nomeArquivo));
            
            // Removida a linha Files.createDirectories(arquivo.getParent()); pois é desnecessária aqui.
            
            boolean deleted = Files.deleteIfExists(arquivo);
            logger.debug("deleteIfExists('{}') => {}", arquivo, deleted);
            return deleted;
        } catch (IOException | InvalidPathException e) {
            logger.error("Erro ao remover arquivo: {}", nomeArquivo, e);
            throw new StorageException("Não foi possível remover o arquivo: " + nomeArquivo, e);
        }
    }

    /**
     * Recupera a foto retornando FotoRecuperada (contendo InputStream).
     * O chamador é responsável por fechar o InputStream retornado.
     */
    @Override
    public FotoRecuperada recuperar(String nomeArquivo) {
        try {
            Path arquivoPath = diretorioFotos.resolve(sanitize(nomeArquivo));

            if (!Files.exists(arquivoPath)) {
                logger.debug("Arquivo não encontrado ao recuperar: {}", arquivoPath);
                return null; // ou adaptar para lançar exceção de domínio, conforme sua API
            }

            InputStream inputStream = Files.newInputStream(arquivoPath);

            return FotoRecuperada.builder()
                    .inputStream(inputStream)
                    .build();

        } catch (IOException | InvalidPathException e) {
            logger.error("Não foi possível recuperar o arquivo: {}", nomeArquivo, e);
            throw new StorageException("Não foi possível recuperar o arquivo: " + nomeArquivo, e);
        }
    }

    private String sanitize(String nome) {
        if (!StringUtils.hasText(nome)) {
            throw new StorageException("Nome de arquivo inválido: " + nome);
        }
        String simples = Paths.get(nome).getFileName().toString();
        return simples.replaceAll("[\\\\/]+", "_");
    }

    public static class StorageException extends RuntimeException {
        public StorageException(String message) { super(message); }
        public StorageException(String message, Throwable cause) { super(message, cause); }
    }
}