package com.algafood.algafood_api.api.model.input;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FotoProdutoInput {

    // 14.3 e 14.4: O MultipartFile em si será validado no Controller/Service

    @NotNull
    private MultipartFile arquivo;

    @NotBlank
    private String descricao;
}