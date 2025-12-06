package com.algafood.algafood_api.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.domain.AbstractAggregateRoot;

import com.algafood.algafood_api.domain.event.PedidoConfirmadoEvent;
import com.algafood.algafood_api.domain.event.PedidoCanceladoEvent;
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
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "PEDIDO")
public class Pedido extends AbstractAggregateRoot<Pedido> {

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

    // ===== Getters e Setters explícitos =====

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTaxaFrete() {
        return taxaFrete;
    }

    public void setTaxaFrete(BigDecimal taxaFrete) {
        this.taxaFrete = taxaFrete;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public OffsetDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(OffsetDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public OffsetDateTime getDataConfirmacao() {
        return dataConfirmacao;
    }

    public void setDataConfirmacao(OffsetDateTime dataConfirmacao) {
        this.dataConfirmacao = dataConfirmacao;
    }

    public OffsetDateTime getDataCancelamento() {
        return dataCancelamento;
    }

    public void setDataCancelamento(OffsetDateTime dataCancelamento) {
        this.dataCancelamento = dataCancelamento;
    }

    public OffsetDateTime getDataEntrega() {
        return dataEntrega;
    }

    public void setDataEntrega(OffsetDateTime dataEntrega) {
        this.dataEntrega = dataEntrega;
    }

    public Endereco getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public void setEnderecoEntrega(Endereco enderecoEntrega) {
        this.enderecoEntrega = enderecoEntrega;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public Restaurante getRestaurante() {
        return restaurante;
    }

    public void setRestaurante(Restaurante restaurante) {
        this.restaurante = restaurante;
    }

    public Usuario getCliente() {
        return cliente;
    }

    public void setCliente(Usuario cliente) {
        this.cliente = cliente;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedido> itens) {
        this.itens = itens;
    }

    // ===== Lógica de transição de status =====

    public void confirmar() {
        if (naoPodeAlterarPara(StatusPedido.CONFIRMADO)) {
            lancarExcecaoAlteracaoStatusInvalida(StatusPedido.CONFIRMADO);
        }
        setStatus(StatusPedido.CONFIRMADO);
        setDataConfirmacao(OffsetDateTime.now());
        registerEvent(new PedidoConfirmadoEvent(this));
    }

    public void cancelar() {
        if (naoPodeAlterarPara(StatusPedido.CANCELADO)) {
            lancarExcecaoAlteracaoStatusInvalida(StatusPedido.CANCELADO);
        }
        setStatus(StatusPedido.CANCELADO);
        setDataCancelamento(OffsetDateTime.now());
        registerEvent(new PedidoCanceladoEvent(this));
    }

    public void entregar() {
        if (naoPodeAlterarPara(StatusPedido.ENTREGUE)) {
            lancarExcecaoAlteracaoStatusInvalida(StatusPedido.ENTREGUE);
        }
        setStatus(StatusPedido.ENTREGUE);
        setDataEntrega(OffsetDateTime.now());
    }

    private boolean naoPodeAlterarPara(StatusPedido novoStatus) {
        return getStatus().naoPodeAlterarPara(novoStatus);
    }

    private void lancarExcecaoAlteracaoStatusInvalida(StatusPedido novoStatus) {
        throw new StatusPedidoNaoPodeSerAlteradoException(
            String.format("Status do pedido %s não pode ser alterado de %s para %s.",
                getCodigo(), getStatus().getDescricao(), novoStatus.getDescricao()));
    }

    @PrePersist
    public void gerarCodigo() {
        if (getCodigo() == null) {
            setCodigo(java.util.UUID.randomUUID().toString());
        }
    }
}
