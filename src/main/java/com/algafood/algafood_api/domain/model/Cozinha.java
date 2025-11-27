package com.algafood.algafood_api.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank; // NOVO: Importação para Bean Validation

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data // Gera Getters, Setters, toString, hashCode e equals
@EqualsAndHashCode(onlyExplicitlyIncluded = true) // Configura como o Spring Data JPA usa hashCode/equals
@Entity
public class Cozinha {

    @EqualsAndHashCode.Include // Inclui o campo 'id' no hashCode e equals
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Ação Corretiva: Adicionar a validação @NotBlank para disparar o 400 Bad Request
    @NotBlank(message = "O nome da cozinha é obrigatório e não pode ser vazio") 
    @Column(nullable = false)
    private String nome;

    /* REMOVA AQUI TODOS OS MÉTODOS GET/SET, HASHCODE/EQUALS, TOSTRING
       O Lombok cuidará deles em tempo de compilação.
    */
}