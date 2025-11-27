package com.algafood.algafood_api.core.spring;

import org.hibernate.dialect.H2Dialect;
import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.dialect.function.StandardSQLFunction;

public class H2CustomDialect extends H2Dialect {

    @Override
    public void initializeFunctionRegistry(FunctionContributions functionContributions) {
        super.initializeFunctionRegistry(functionContributions);

        // --- SOLUÇÃO PARA O ERRO DE CRITERIA/TIMESTAMPADD ---
        // Registrar funções nativas do H2 para uso direto no CriteriaBuilder,
        // contornando o erro de validação de 'TEMPORAL_UNIT'.

        // 1. Registrar a função DATEADD do H2.
        // Usamos StandardSQLFunction para que o Hibernate não tente reescrever para timestampadd().
        // Esta função será usada para aplicar o 'timeOffset'.
        // Sintaxe H2: DATEADD(unit, count, datetime)
        functionContributions.getFunctionRegistry().register(
            "dateadd",
            new StandardSQLFunction("dateadd", StandardBasicTypes.TIMESTAMP)
        );

        // 2. Registrar a função FORMATDATETIME do H2.
        // Esta função será usada para agrupar e formatar a data (GROUP BY).
        // Sintaxe H2: FORMATDATETIME(datetime, format)
        functionContributions.getFunctionRegistry().register(
            "formatdatetime",
            new StandardSQLFunction("formatdatetime", StandardBasicTypes.STRING)
        );
        
        // --- OBS: Mapeamentos Anteriores Removidos ---
        // Os mapeamentos anteriores ("date_format", "convert_tz", "timezone")
        // foram removidos para focar na solução e evitar conflitos.
    }
}