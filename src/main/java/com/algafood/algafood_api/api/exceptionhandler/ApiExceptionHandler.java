package com.algafood.algafood_api.api.exceptionhandler;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.Nullable;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.server.ResponseStatusException; // NOVO IMPORT NECESSÁRIO!

// CORREÇÃO CRÍTICA: Importar Problem e ProblemType do pacote 'api'
import com.algafood.algafood_api.api.Problem; 
import com.algafood.algafood_api.api.ProblemType; 

import com.algafood.algafood_api.domain.exception.EntidadeEmUsoException;
import com.algafood.algafood_api.domain.exception.EntidadeNaoEncontradaException;
import com.algafood.algafood_api.domain.exception.NegocioException;

@ControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    public static final String MSG_ERRO_GENERICA_USUARIO = "Ocorreu um erro interno inesperado no sistema. Tente novamente, e se o problema persistir, entre em contato com o administrador do sistema.";

    // 1. TRATAMENTO PARA 404 NOT FOUND (EntidadeNaoEncontradaException)
    @ExceptionHandler(EntidadeNaoEncontradaException.class)
    public ResponseEntity<?> handleEntidadeNaoEncontrada(EntidadeNaoEncontradaException ex, WebRequest request) {

        HttpStatus status = HttpStatus.NOT_FOUND;
        ProblemType problemType = ProblemType.RECURSO_NAO_ENCONTRADO;
        String detail = ex.getMessage();

        Problem problem = createProblemBuilder(status, problemType, detail)
                .userMessage(detail) // Adiciona userMessage específica
                .build();

        return handleExceptionInternal(ex, problem, new HttpHeaders(), status, request);
    }

    // NOVO MÉTODO (ITEM 3): TRATAMENTO PARA 400 BAD REQUEST (NegocioException)
    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<?> handleNegocio(NegocioException ex, WebRequest request) {

        HttpStatus status = HttpStatus.BAD_REQUEST;
        ProblemType problemType = ProblemType.ERRO_NEGOCIO;
        String detail = ex.getMessage();

        Problem problem = createProblemBuilder(status, problemType, detail)
                .userMessage(detail) // Adiciona a mensagem do erro de negócio para o usuário
                .build();

        return handleExceptionInternal(ex, problem, new HttpHeaders(), status, request);
    }

    // 2. TRATAMENTO PARA 409 CONFLICT (EntidadeEmUsoException)
    @ExceptionHandler(EntidadeEmUsoException.class)
    public ResponseEntity<?> handleEntidadeEmUso(EntidadeEmUsoException ex, WebRequest request) {

        HttpStatus status = HttpStatus.CONFLICT;
        ProblemType problemType = ProblemType.ENTIDADE_EM_USO;
        String detail = ex.getMessage();

        Problem problem = createProblemBuilder(status, problemType, detail)
                .userMessage(detail) // Adiciona userMessage específica
                .build();

        return handleExceptionInternal(ex, problem, new HttpHeaders(), status, request);
    }

    // ** NOVO MÉTODO: TRATAMENTO PARA ResponseStatusException (404 lançado no CozinhaController) **
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> handleResponseStatusException(ResponseStatusException ex, WebRequest request) {

        HttpStatus status = (HttpStatus) ex.getStatusCode();
        String detail = ex.getReason(); // O 'reason' é a mensagem que o CozinhaController passou (e.getMessage())
        ProblemType problemType = ProblemType.RECURSO_NAO_ENCONTRADO; // Usamos o tipo 404

        Problem problem = createProblemBuilder(status, problemType, detail)
                .userMessage(detail) // Usa a mensagem de negócio para o usuário final
                .build();

        return handleExceptionInternal(ex, problem, new HttpHeaders(), status, request);
    }
    // ** FIM NOVO MÉTODO **

    // 3. TRATAMENTO PARA 400 BAD REQUEST (MethodArgumentNotValidException) - Validação de Dados
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        HttpStatus httpStatus = (HttpStatus) status;

        ProblemType problemType = ProblemType.DADOS_INVALIDOS;
        String detail = "Um ou mais campos estão inválidos. Faça o preenchimento correto e tente novamente.";

        java.util.List<Problem.Field> problemFields = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> Problem.Field.builder()
                        .name(fieldError.getField())
                        .userMessage(fieldError.getDefaultMessage())
                        .build())
                .collect(Collectors.toList());

        Problem problem = createProblemBuilder(httpStatus, problemType, detail)
                .userMessage(detail)
                .fields(problemFields)
                .build();

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    // 4. TRATAMENTO PARA 400 BAD REQUEST (HttpMessageNotReadableException) - Erro de Sintaxe JSON
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        HttpStatus httpStatus = (HttpStatus) status;

        ProblemType problemType = ProblemType.MENSAGEM_INCOMPREENSIVEL;
        String detail = "O corpo da requisição está inválido. Verifique erro de sintaxe ou tipo de dados.";

        Problem problem = createProblemBuilder(httpStatus, problemType, detail)
                .userMessage(detail)
                .build();

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    // 5. Customizando o tratamento para 415 (Unsupported Media Type)
    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        HttpStatus httpStatus = (HttpStatus) status;

        ProblemType problemType = ProblemType.MIDIA_NAO_SUPORTADA;
        String detail = String.format("O tipo de mídia do corpo da requisição ('%s') não é suportado. "
                + "Por favor, use 'application/json'.", ex.getContentType());

        Problem problem = createProblemBuilder(httpStatus, problemType, detail)
                .userMessage(detail) // Adiciona userMessage específica
                .build();

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    // 6. TRATAMENTO DE EXCEÇÃO GENÉRICA (Qualquer Exception não mapeada - Status 500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUncaught(Exception ex, WebRequest request) {

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ProblemType problemType = ProblemType.ERRO_DE_SISTEMA;
        String detail = MSG_ERRO_GENERICA_USUARIO;

        // Logamos a exceção (stack trace) no console para fins de debug
        System.err.println(ex.getMessage());
        ex.printStackTrace(System.err);

        Problem problem = createProblemBuilder(status, problemType, detail)
                .userMessage(MSG_ERRO_GENERICA_USUARIO) // Mensagem amigável forçada para o usuário
                .build();

        return handleExceptionInternal(ex, problem, new HttpHeaders(), status, request);
    }

    // 7. Método Sobrescrito (Fallback)
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, @Nullable Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        HttpStatus httpStatus = (HttpStatus) status;

        if (body == null || body instanceof String) {

            // Define a userMessage: genérica para 5xx, ou o ReasonPhrase para outros (ex: 405 Method Not Allowed)
            String userMessage = httpStatus.is5xxServerError() ? MSG_ERRO_GENERICA_USUARIO : httpStatus.getReasonPhrase();

            body = Problem.builder()
                    .timestamp(LocalDateTime.now())
                    .status(httpStatus.value())
                    // Usamos o tipo ERRO_DE_SISTEMA para 5xx e MENSAGEM_INCOMPREENSIVEL/ERRO_NEGOCIO para outros.
                    .type(httpStatus.is5xxServerError() ? ProblemType.ERRO_DE_SISTEMA.getUri() : ProblemType.MENSAGEM_INCOMPREENSIVEL.getUri())
                    .title(httpStatus.getReasonPhrase())
                    .detail(httpStatus.getReasonPhrase())
                    .userMessage(userMessage)
                    .build();
        }

        return super.handleExceptionInternal(ex, body, headers, status, request);
    }

    // 8. Método Utilitário (Builder Pattern)
    private Problem.ProblemBuilder createProblemBuilder(HttpStatus status,
            ProblemType problemType, String detail) {

        return Problem.builder()
                .status(status.value())
                .type(problemType.getUri())
                .title(problemType.getTitle())
                .detail(detail)
                .timestamp(LocalDateTime.now());
    }
}