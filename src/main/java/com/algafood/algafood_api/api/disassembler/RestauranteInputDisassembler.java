package com.algafood.algafood_api.api.disassembler;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.algafood.algafood_api.api.model.input.RestauranteInput;
import com.algafood.algafood_api.domain.model.Cozinha;
import com.algafood.algafood_api.domain.model.Restaurante;
import com.algafood.algafood_api.domain.model.FormaPagamento;
import com.algafood.algafood_api.domain.exception.EntidadeNaoEncontradaException; // Importe esta exceção

// ATENÇÃO: Para o Restaurante, o Disassembler precisa buscar a Cozinha no BD!
@Component
public class RestauranteInputDisassembler {

    @Autowired
    private ModelMapper modelMapper;

    // Converte o DTO de Entrada (Input) para a Entidade de Domínio
    public Restaurante toDomainObject(RestauranteInput restauranteInput) {
        return modelMapper.map(restauranteInput, Restaurante.class);
    }

    // Copia as propriedades do DTO de Entrada para uma Entidade existente (Atualização)
    public void copyToDomainObject(RestauranteInput restauranteInput, Restaurante restaurante) {
        // Para evitar a exceção org.hibernate.HibernateException: identifier of an instance of 
        // com.algafood.algafood_api.domain.model.Cozinha was altered from 1 to 2
        // Criamos uma nova instância de Cozinha e forçamos a troca antes do mapeamento.
        // O ModelMapper, ao fazer a cópia, tentaria alterar a Cozinha diretamente, o que é proibido pelo JPA.
        restaurante.setCozinha(new Cozinha()); 
        
        // Se Restaurante tivesse coleção (ex: formasPagamento), teríamos que fazer o mesmo:
        // restaurante.setFormasPagamento(new HashSet<>());
        
        modelMapper.map(restauranteInput, restaurante);
    }
}