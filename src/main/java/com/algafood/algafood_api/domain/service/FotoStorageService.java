package com.algafood.algafood_api.domain.service;

import java.io.InputStream;

import lombok.Builder;
import lombok.Getter;

public interface FotoStorageService {

    void armazenar(NovaFoto novaFoto);

    void remover(String nomeArquivo);

    void substituir(String nomeArquivoExistente, NovaFoto novaFoto);

    // 🏆 NOVO MÉTODO OBRIGATÓRIO (CAUSA DO ERRO)
    FotoRecuperada recuperar(String nomeArquivo); 

    // 🏆 NOVA CLASSE ANINHADA OBRIGATÓRIA (CAUSA DO ERRO DE SYMBOL)
    @Builder
    @Getter
    class FotoRecuperada {
        private InputStream inputStream;
        private String url;
        
        public boolean temUrl() {
            return url != null;
        }

        public boolean temInputStream() {
            return inputStream != null;
        }
    }

    // A classe NovaFoto já deve estar aqui
    @Builder
    @Getter
    class NovaFoto {
        private String nomeArquivo;
        private String contentType;
        private InputStream inputStream;
    }
}