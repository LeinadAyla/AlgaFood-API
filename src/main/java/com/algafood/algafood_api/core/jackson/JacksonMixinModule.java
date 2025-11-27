package com.algafood.algafood_api.core.jackson;

import org.springframework.data.domain.Page;
import com.fasterxml.jackson.databind.module.SimpleModule;

public class JacksonMixinModule extends SimpleModule {

    private static final long serialVersionUID = 1L;

    public JacksonMixinModule() {
        super("Jackson Custom Serializers Module");

        // APLICANDO O CASTING EXPLÍCITO PARA RESOLVER A INCOMPATIBILIDADE DE TIPOS
        // Isso força a conversão do Page.class (sem generics) para o tipo que o Jackson espera (com generics wildcard).
        addSerializer((Class<Page<?>>) (Class<?>) Page.class, new PageJsonSerializer());
    }

}