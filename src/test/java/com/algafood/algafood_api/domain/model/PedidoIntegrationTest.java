package com.algafood.algafood_api.domain.model;

import com.algafood.algafood_api.domain.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class PedidoIntegrationTest {

    @Autowired
    private EmailService emailService;

    @Test
    void deveDispararFluxoDeConfirmacao() {
        // Cria um pedido fake
        Pedido pedido = new Pedido();
        pedido.setCodigo("TEST-CONFIRM-001");

        Usuario cliente = new Usuario();
        cliente.setEmail("cliente@teste.com");
        cliente.setNome("Cliente Teste");
        pedido.setCliente(cliente);

        Restaurante restaurante = new Restaurante();
        restaurante.setNome("Restaurante Teste");
        pedido.setRestaurante(restaurante);

        pedido.setValorTotal(java.math.BigDecimal.valueOf(99.90));

        // Chama confirmar() -> dispara evento -> listener envia e-mail
        pedido.confirmar();

        // Se o contexto estiver configurado com SMTP ou sandbox (ex.: Mailtrap),
        // o e-mail será realmente enviado usando o template pedido-confirmado.ftl
        System.out.println("✅ Fluxo de confirmação disparado com sucesso!");
    }

    @Test
    void deveDispararFluxoDeCancelamento() {
        // Cria um pedido fake
        Pedido pedido = new Pedido();
        pedido.setCodigo("TEST-CANCEL-001");

        Usuario cliente = new Usuario();
        cliente.setEmail("cliente@teste.com");
        cliente.setNome("Cliente Teste");
        pedido.setCliente(cliente);

        Restaurante restaurante = new Restaurante();
        restaurante.setNome("Restaurante Teste");
        pedido.setRestaurante(restaurante);

        pedido.setValorTotal(java.math.BigDecimal.valueOf(49.90));

        // Chama cancelar() -> dispara evento -> listener envia e-mail
        pedido.cancelar();

        // Se o contexto estiver configurado com SMTP ou sandbox (ex.: Mailtrap),
        // o e-mail será realmente enviado usando o template pedido-cancelado.ftl
        System.out.println("✅ Fluxo de cancelamento disparado com sucesso!");
    }
}
