package com.algafood.algafood_api.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
@Embeddable // Indica que esta classe é um tipo incorporável (não é uma entidade JPA separada)
public class Endereco {

    @Column(name = "endereco_cep")
    private String cep;

    @Column(name = "endereco_logradouro")
    private String logradouro;

    @Column(name = "endereco_numero")
    private String numero;

    @Column(name = "endereco_complemento")
    private String complemento;

    @Column(name = "endereco_bairro")
    private String bairro;

    // Relacionamento com Cidade
    @ManyToOne // Endereco está dentro de Restaurante, mas Cidade é uma Entidade
    @JoinColumn(name = "endereco_cidade_id")
    private Cidade cidade;
}