package com.algafood.algafood_api.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import com.algafood.algafood_api.domain.exception.StatusPedidoNaoPodeSerAlteradoException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "PEDIDO")
public class Pedido {

    // Código de rastreamento do pedido (UUID), exposto na API
    @EqualsAndHashCode.Include
    @Column(nullable = false, updatable = false)
    private String codigo;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "SUBTOTAL")
    private BigDecimal subtotal;

    @Column(name = "TAXA_FRETE")
    private BigDecimal taxaFrete;

    @Column(name = "VALOR_TOTAL")
    private BigDecimal valorTotal;

    @CreationTimestamp
    @Column(name = "DATA_CRIACAO")
    private OffsetDateTime dataCriacao;

    @Column(name = "DATA_CONFIRMACAO")
    private OffsetDateTime dataConfirmacao;

    @Column(name = "DATA_CANCELAMENTO")
    private OffsetDateTime dataCancelamento;

    @Column(name = "DATA_ENTREGA")
    private OffsetDateTime dataEntrega;

    @Embedded
    private Endereco enderecoEntrega;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS")
    private StatusPedido status = StatusPedido.CRIADO;

    // Relações
    @ManyToOne
    @JoinColumn(name = "FORMA_PAGAMENTO_ID", nullable = false)
    private FormaPagamento formaPagamento;

    @ManyToOne
    @JoinColumn(name = "RESTAURANTE_ID", nullable = false)
    private Restaurante restaurante;

    @ManyToOne
    @JoinColumn(name = "USUARIO_CLIENTE_ID", nullable = false)
    private Usuario cliente;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL)
    private List<ItemPedido> itens = new ArrayList<>();

    // =========================================================================
    // ⭐ LÓGICA DE TRANSIÇÃO DE STATUS (DOMÍNIO RICO)
    // =========================================================================

    /**
     * Tenta alterar o status para CONFIRMADO.
     * @throws StatusPedidoNaoPodeSerAlteradoException se a transição for inválida.
     */
    public void confirmar() {
        if (naoPodeAlterarPara(StatusPedido.CONFIRMADO)) {
            lancarExcecaoAlteracaoStatusInvalida(StatusPedido.CONFIRMADO);
        }

        setStatus(StatusPedido.CONFIRMADO);
        setDataConfirmacao(OffsetDateTime.now());
    }

    /**
     * Tenta alterar o status para CANCELADO.
     * @throws StatusPedidoNaoPodeSerAlteradoException se a transição for inválida.
     */
    public void cancelar() {
        if (naoPodeAlterarPara(StatusPedido.CANCELADO)) {
            lancarExcecaoAlteracaoStatusInvalida(StatusPedido.CANCELADO);
        }

        setStatus(StatusPedido.CANCELADO);
        setDataCancelamento(OffsetDateTime.now());
    }

    /**
     * Tenta alterar o status para ENTREGUE.
     * @throws StatusPedidoNaoPodeSerAlteradoException se a transição for inválida.
     */
    public void entregar() {
        if (naoPodeAlterarPara(StatusPedido.ENTREGUE)) {
            lancarExcecaoAlteracaoStatusInvalida(StatusPedido.ENTREGUE);
        }

        setStatus(StatusPedido.ENTREGUE);
        setDataEntrega(OffsetDateTime.now());
    }
    
    // --- Métodos de Validação e Auxiliares ---
    
    /**
     * Verifica se o status atual não permite a transição para o novo status.
     * A lógica é delegada ao Enum StatusPedido.
     */
    private boolean naoPodeAlterarPara(StatusPedido novoStatus) {
        return getStatus().naoPodeAlterarPara(novoStatus);
    }
    
    /**
     * Lança a exceção padronizada para transições de status inválidas.
     */
    private void lancarExcecaoAlteracaoStatusInvalida(StatusPedido novoStatus) {
        throw new StatusPedidoNaoPodeSerAlteradoException(
            String.format("Status do pedido %s não pode ser alterado de %s para %s.",
                getCodigo(), getStatus().getDescricao(), novoStatus.getDescricao()));
    }

    /**
     * Método que garante a geração do UUID antes de persistir.
     */
    @PrePersist
    public void gerarCodigo() {
        if (getCodigo() == null) {
            setCodigo(java.util.UUID.randomUUID().toString());
        }
    }
}