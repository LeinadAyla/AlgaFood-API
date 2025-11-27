package com.algafood.algafood_api.domain.service.estatisticas;

import com.algafood.algafood_api.domain.filter.VendaDiariaFilter;

public interface VendaReportService {

    // Retorna o conteúdo binário (bytes) do PDF
    byte[] emitirVendasDiarias(VendaDiariaFilter filtro, String timeOffset);
}