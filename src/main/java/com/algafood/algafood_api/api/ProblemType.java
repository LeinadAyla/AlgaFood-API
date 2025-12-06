package com.algafood.algafood_api.api;

public enum ProblemType {

    RECURSO_NAO_ENCONTRADO("/recurso-nao-encontrado", "Recurso não encontrado"),
    ENTIDADE_EM_USO("/entidade-em-uso", "Entidade em uso"),
    ERRO_NEGOCIO("/erro-negocio", "Violação de regra de negócio"),
    MIDIA_NAO_SUPORTADA("/midia-nao-suportada", "Mídia não suportada"),
    DADOS_INVALIDOS("/dados-invalidos", "Dados inválidos"),
    MENSAGEM_INCOMPREENSIVEL("/mensagem-incompreensivel", "Mensagem incompreensível"),
    ERRO_DE_SISTEMA("/erro-de-sistema", "Erro de sistema"); // Tipo para 500 Internal Server Error

    private final String title;
    private final String uri;

    ProblemType(String path, String title) {
        this.uri = "https://algafood.com.br" + path;
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public String getUri() {
        return uri;
    }
}
