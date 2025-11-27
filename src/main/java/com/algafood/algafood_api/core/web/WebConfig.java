package com.algafood.algafood_api.core.web; // PACOTE CORRIGIDO

import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Sobrescreve a lista padrão de Message Converters do Spring
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        
        // 1. Cria um novo ByteArrayHttpMessageConverter
        ByteArrayHttpMessageConverter pdfConverter = new ByteArrayHttpMessageConverter();

        // 2. Define explicitamente que ele suporta o MediaType.APPLICATION_PDF
        // Isso resolve a org.springframework.web.HttpMediaTypeNotAcceptableException
        pdfConverter.setSupportedMediaTypes(List.of(MediaType.APPLICATION_PDF));

        // 3. Adiciona este conversor no início da lista para ter prioridade
        converters.add(0, pdfConverter);
    }
}