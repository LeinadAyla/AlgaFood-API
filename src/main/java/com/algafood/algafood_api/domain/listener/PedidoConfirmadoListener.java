package com.algafood.algafood_api.domain.listener;

import com.algafood.algafood_api.domain.event.PedidoConfirmadoEvent;
import com.algafood.algafood_api.domain.service.EmailService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class PedidoConfirmadoListener {

    private final EmailService emailService;

    public PedidoConfirmadoListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoConfirmarPedido(PedidoConfirmadoEvent event) {
        // 🚀 Reage ao evento e dispara o e-mail
        emailService.enviarEmailConfirmacao(event.getPedido());
    }
}
