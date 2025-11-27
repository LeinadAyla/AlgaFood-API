package com.algafood.algafood_api.api.model.input;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

// IMPORTS AJUSTADOS (AGORA APONTANDO PARA OS SUB-PACOTES CORRETOS)
import com.algafood.algafood_api.api.model.input.restaurante.RestauranteIdInput;
import com.algafood.algafood_api.api.model.input.endereco.EnderecoInput;

@Getter
@Setter
public class PedidoInput {

    @Valid
    @NotNull
    private RestauranteIdInput restaurante;

    @Valid
    @NotNull
    private FormaPagamentoIdInput formaPagamento;

    @Valid
    @NotNull
    private EnderecoInput enderecoEntrega;

    @Valid
    @NotNull
    @Size(min = 1)
    private List<ItemPedidoInput> itens;

}