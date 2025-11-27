package com.algafood.algafood_api.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set; // IMPORT JÁ EXISTENTE

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import lombok.Data;
import lombok.EqualsAndHashCode;

// ** INÍCIO DA ADIÇÃO DA NAMED QUERY **
@NamedQuery(name = "Restaurante.findByTaxaFrete",
    query = "from Restaurante where taxaFrete = :taxaFrete")
// ** FIM DA ADIÇÃO DA NAMED QUERY **
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
public class Restaurante {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nome;

    @Column(name = "taxa_frete", nullable = false)
    private BigDecimal taxaFrete;

    // Relacionamento Many-to-One com Cozinha
    @ManyToOne
    @JoinColumn(name = "cozinha_id", nullable = false)
    private Cozinha cozinha;

    // Campos de status (Adicionados para compilação do Controller/Service)
    @Column(nullable = false)
    private Boolean ativo = Boolean.TRUE;

    @Column(nullable = false)
    private Boolean aberto = Boolean.FALSE;

    // ⭐ NOVOS: Data de Cadastro e Atualização (Cruciais para Entidades)
    // 🛠️ CORREÇÃO: Adicionando 'name' explícito para data_cadastro (CORRIGE ERRO SQL)
    @CreationTimestamp
    @Column(nullable = false, columnDefinition = "datetime", name = "data_cadastro")
    private OffsetDateTime dataCadastro;

    // 🛠️ CORREÇÃO: Adicionando 'name' explícito para data_atualizacao (CORRIGE ERRO SQL)
    @UpdateTimestamp
    @Column(nullable = false, columnDefinition = "datetime", name = "data_atualizacao")
    private OffsetDateTime dataAtualizacao;

    // ⭐ Adicionando Address (Supondo que você use @Embedded na sua arquitetura)
    @Embedded
    private Endereco endereco;

    // ⭐ Adicionando Pedidos (Supondo que você terá relacionamento @OneToMany)
    @OneToMany(mappedBy = "restaurante")
    private List<Pedido> pedidos = new ArrayList<>();


    // ⭐ RELACIONAMENTO MANY-TO-MANY COM FormaPagamento (LADO DONO)
    @ManyToMany
    @JoinTable(name = "restaurante_forma_pagamento", // Nome da tabela de ligação
            joinColumns = @JoinColumn(name = "restaurante_id"),
            inverseJoinColumns = @JoinColumn(name = "forma_pagamento_id"))
    private Set<FormaPagamento> formasPagamento = new HashSet<>();

    // ⭐ NOVO: RELACIONAMENTO MANY-TO-MANY COM Usuario (Responsáveis)
    @ManyToMany
    @JoinTable(name = "restaurante_usuario_responsavel", // Tabela de ligação
            joinColumns = @JoinColumn(name = "restaurante_id"),
            inverseJoinColumns = @JoinColumn(name = "usuario_id")) // Coluna referencia Usuario
    private Set<Usuario> responsaveis = new HashSet<>();

    // ⭐ MÉTODOS AUXILIARES PARA GERENCIAMENTO DO STATUS (CRUCIAIS PARA O CONTROLLER)

    public void ativar() {
        setAtivo(true);
    }

    public void inativar() {
        setAtivo(false);
    }

    public void abrir() {
        setAberto(true);
    }

    public void fechar() {
        setAberto(false);
    }

    // ⭐ MÉTODOS AUXILIARES PARA GERENCIAMENTO DA COLEÇÃO DE FORMAS DE PAGAMENTO

    public boolean adicionarFormaPagamento(FormaPagamento formaPagamento) {
        return getFormasPagamento().add(formaPagamento);
    }

    public boolean removerFormaPagamento(FormaPagamento formaPagamento) {
        return getFormasPagamento().remove(formaPagamento);
    }

    // ⭐ NOVO: MÉTODOS AUXILIARES PARA GERENCIAMENTO DA COLEÇÃO DE RESPONSÁVEIS

    public boolean adicionarResponsavel(Usuario usuario) {
        return getResponsaveis().add(usuario);
    }

    public boolean removerResponsavel(Usuario usuario) {
        return getResponsaveis().remove(usuario);
    }

    // ⭐ NOVO: MÉTODO AUXILIAR PARA VERIFICAÇÃO DE FORMA DE PAGAMENTO (CORRIGE ERRO 1)
    public boolean aceitaFormaPagamento(FormaPagamento formaPagamento) {
        // Usa o método .contains() do Set para verificar a existência
        return getFormasPagamento().contains(formaPagamento);
    }
}