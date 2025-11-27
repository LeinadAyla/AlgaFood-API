package com.algafood.algafood_api.domain.model;

import java.math.BigDecimal;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
public class Produto {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String descricao;
    private BigDecimal preco;
    private Boolean ativo;

    @ManyToOne // Muitos Produtos para Um Restaurante
    private Restaurante restaurante;

    // Relacionamento 1:1 bidirecional (lado inverso)
    // FetchType.LAZY: Garante que a foto só seja carregada quando for explicitamente solicitada.
    // orphanRemoval = true: Exclui a entidade FotoProduto quando for removida da coleção (ou, neste caso, setada para null).
    @OneToOne(mappedBy = "produto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private FotoProduto foto;
}