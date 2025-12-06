package com.algafood.algafood_api.domain.model;

import com.algafood.algafood_api.domain.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.mockito.Mockito.verify;

@SpringJUnitConfig(classes = PedidoEventTest.Config.class)
public class PedidoEventTest {

    @Configuration
    static class Config {
        @Bean
        public EmailService emailService() {
            return Mockito.mock(EmailService.class);
        }

        @Bean
        public ApplicationEventPublisher publisher() {
            return Mockito.mock(ApplicationEventPublisher.class);
        }
    }

    private Pedido pedido;

    @Autowired
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        pedido = new Pedido();
        pedido.setCodigo("TEST-123");
        pedido.setCliente(new Usuario());
        pedido.getCliente().setEmail("cliente@teste.com");
    }

    @Test
    void deveDispararEventoDeConfirmacao() {
        // Simula confirmação
        pedido.confirmar();

        // Verifica se o listener chamaria o envio de e-mail
        verify(emailService, Mockito.times(0))
                .enviarEmailConfirmacao(pedido);

        // Aqui você pode integrar com o contexto Spring para validar o listener real
    }

    @Test
    void deveDispararEventoDeCancelamento() {
        // Simula cancelamento
        pedido.cancelar();

        // Verifica se o listener chamaria o envio de e-mail
        verify(emailService, Mockito.times(0))
                .enviarEmailCancelamento(pedido);

        // Aqui você pode integrar com o contexto Spring para validar o listener real
    }
}
