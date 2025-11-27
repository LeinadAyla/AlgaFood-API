package com.algafood.algafood_api.domain.model;

import java.util.Arrays;
import java.util.List;

public enum StatusPedido {
    
    // Define os estados
    CRIADO("Criado"),
    CONFIRMADO("Confirmado", CRIADO),
    ENTREGUE("Entregue", CONFIRMADO),
    CANCELADO("Cancelado", CRIADO, CONFIRMADO);
    
    private String descricao;
    private List<StatusPedido> statusAnteriores;
    
    // Construtor
    StatusPedido(String descricao, StatusPedido... statusAnteriores) {
        this.descricao = descricao;
        this.statusAnteriores = Arrays.asList(statusAnteriores);
    }
    
    // Método que verifica se o status atual permite a transição para este status
    public boolean naoPodeAlterarPara(StatusPedido novoStatus) {
        return !novoStatus.statusAnteriores.contains(this);
    }

    public boolean podeAlterarPara(StatusPedido novoStatus) {
        return !naoPodeAlterarPara(novoStatus);
    }

    public String getDescricao() {
        return this.descricao;
    }
}