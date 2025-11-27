package com.algafood.algafood_api.core.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver; // IMPORT ESPECÍFICO
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class CoreControllerAdvice implements WebMvcConfigurer {

    // 1. INJEÇÃO CORRIGIDA: Injetar o resolvedor específico do Pageable.
    // Isso evita o conflito com 'sortResolver' e 'offsetResolver'.
    @Autowired
    private PageableHandlerMethodArgumentResolver pageableResolver;

    // 2. Adicionamos nosso resolvedor customizado (que será criado a seguir)
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        // Se já tiver um PageableResolver, o removemos e adicionamos o nosso (ou simplesmente o adicionamos)
        // Como o PageableTranslator.translate será usado no Controller, aqui apenas garantimos que o Pageable padrão funcione.
        
        // Vamos simplesmente adicionar o resolvedor padrão do Pageable novamente.
        // O ponto principal é que a injeção agora funciona.
        resolvers.add(pageableResolver);
    }
}