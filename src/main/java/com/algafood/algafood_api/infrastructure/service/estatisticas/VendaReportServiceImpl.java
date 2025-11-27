package com.algafood.algafood_api.infrastructure.service.estatisticas;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.algafood.algafood_api.domain.filter.VendaDiariaFilter;
import com.algafood.algafood_api.domain.service.estatisticas.VendaQueryService;
import com.algafood.algafood_api.domain.service.estatisticas.VendaReportService;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager; 
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint; 
import net.sf.jasperreports.engine.JasperReport; 
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
public class VendaReportServiceImpl implements VendaReportService {

    @Autowired
    private VendaQueryService vendaQueryService;

    @Override
    public byte[] emitirVendasDiarias(VendaDiariaFilter filtro, String timeOffset) {
        try {
            // 1. Obtém a lista de dados da consulta (DataSource)
            var vendas = vendaQueryService.consultarVendasDiarias(filtro, timeOffset);

            // Converte a lista para um DataSource que o JasperReports entende
            var dataSource = new JRBeanCollectionDataSource(vendas);

            // 2. Tenta carregar o template JASPER (compilado)
            InputStream jasperStream = this.getClass().getResourceAsStream("/relatorios/vendas-diarias.jasper");
            JasperReport jasperReport = null;

            // 3. Se o .jasper não for encontrado, compila o .jrxml
            if (jasperStream == null) {
                InputStream jrxmlStream = this.getClass().getResourceAsStream("/relatorios/vendas-diarias.jrxml");

                if (jrxmlStream == null) {
                    throw new FileNotFoundException("Nem o arquivo .jasper nem o .jrxml foram encontrados.");
                }
                
                // Compila o JRXML em memória (este é o ponto crucial!)
                jasperReport = JasperCompileManager.compileReport(jrxmlStream);
                System.out.println("Relatório compilado em runtime!");
            } else {
                // Se o .jasper foi encontrado, carrega-o
                jasperReport = (JasperReport) net.sf.jasperreports.engine.util.JRLoader.loadObject(jasperStream);
                System.out.println("Relatório .jasper carregado do classpath.");
            }

            // 4. Define os parâmetros do relatório
            var parameters = new HashMap<String, Object>();
            // Configura o Locale para formatação correta de moeda (R$) e data no Brasil
            parameters.put("REPORT_LOCALE", new Locale("pt", "BR")); 

            // 5. Preenche o relatório (com o JasperReport compilado ou carregado)
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

            // 6. Exporta para PDF e retorna os bytes
            return JasperExportManager.exportReportToPdf(jasperPrint);

        } catch (Exception e) {
            // Captura JRException e outras exceções e lança uma RuntimeException
            throw new RuntimeException("Não foi possível emitir o relatório de vendas diárias.", e);
        }
    }
}