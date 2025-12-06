package com.algafood.algafood_api.domain.listener;

import com.algafood.algafood_api.domain.event.PedidoCanceladoEvent;
import com.algafood.algafood_api.domain.service.EmailService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class PedidoCanceladoListener {

    private final EmailService emailService;

    public PedidoCanceladoListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoCancelarPedido(PedidoCanceladoEvent event) {
        // 🚀 Reage ao evento e dispara o e-mail de cancelamento
        emailService.enviarEmailCancelamento(event.getPedido());
    }
}
