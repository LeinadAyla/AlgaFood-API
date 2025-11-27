package com.algafood.algafood_api.api.controller;

import com.algafood.algafood_api.api.openapi.model.ProblemModelOpenApi;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.algafood.algafood_api.domain.filter.VendaDiariaFilter;
import com.algafood.algafood_api.domain.model.dto.VendaDiaria;
import com.algafood.algafood_api.domain.service.estatisticas.VendaQueryService;
import com.algafood.algafood_api.domain.service.estatisticas.VendaReportService;

@RestController
@RequestMapping("/estatisticas")
public class EstatisticasController {

    @Autowired
    private VendaQueryService vendaQueryService;
    
    @Autowired
    private VendaReportService vendaReportService;

    // Endpoint: /estatisticas/vendas-diarias (JSON)
    @GetMapping("/vendas-diarias")
    public List<VendaDiaria> consultarVendasDiarias(VendaDiariaFilter filtro,
            @RequestParam(required = false, defaultValue = "+00:00") String timeOffset) {

        return vendaQueryService.consultarVendasDiarias(filtro, timeOffset);
    }
    
    // NOVO ENDPOINT: /estatisticas/vendas-diarias (PDF)
    // O Spring diferencia este método pelo 'produces' no header Accept
    @GetMapping(path = "/vendas-diarias", produces = "application/pdf")
    public ResponseEntity<byte[]> emitirVendasDiariasPdf(VendaDiariaFilter filtro,
            @RequestParam(required = false, defaultValue = "+00:00") String timeOffset) {

        byte[] bytesPdf = vendaReportService.emitirVendasDiarias(filtro, timeOffset);

        // Retorna o PDF com headers corretos
        return ResponseEntity.ok()
                // Define o tipo de conteúdo como PDF
                .header(HttpHeaders.CONTENT_TYPE, "application/pdf") 
                // Define o nome do arquivo para download (attachment)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"vendas-diarias.pdf\"")
                .body(bytesPdf);
    }
}