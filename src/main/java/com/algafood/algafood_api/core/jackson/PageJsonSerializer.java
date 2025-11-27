package com.algafood.algafood_api.core.jackson;

import java.io.IOException;

import org.springframework.data.domain.Page;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

// Define como qualquer objeto Page do Spring Data deve ser serializado para JSON
public class PageJsonSerializer extends JsonSerializer<Page<?>> {

    @Override
    public void serialize(Page<?> page, JsonGenerator gen, SerializerProvider serializers) 
            throws IOException {
        
        // Inicia a criação do objeto JSON de saída (que substitui o formato padrão da Page)
        gen.writeStartObject();
        
        // 1. O conteúdo (a lista de objetos)
        gen.writeObjectField("content", page.getContent());
        
        // 2. Metadados
        gen.writeNumberField("totalElements", page.getTotalElements());
        gen.writeNumberField("totalPages", page.getTotalPages());
        gen.writeNumberField("size", page.getSize());
        gen.writeNumberField("number", page.getNumber());
        
        // 3. Finaliza o objeto
        gen.writeEndObject();
    }

}