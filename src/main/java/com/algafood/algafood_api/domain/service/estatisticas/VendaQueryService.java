package com.algafood.algafood_api.domain.service.estatisticas;

import java.util.List;

import com.algafood.algafood_api.domain.filter.VendaDiariaFilter;
import com.algafood.algafood_api.domain.model.dto.VendaDiaria;

public interface VendaQueryService {

    // Método que busca as vendas diárias, aceitando um filtro e um Timezone
    List<VendaDiaria> consultarVendasDiarias(VendaDiariaFilter filtro, String timeOffset);

}