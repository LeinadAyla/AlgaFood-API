package com.algafood.algafood_api.core.model;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PageModel<T> {

    private List<T> content;
    private Long totalElements;
    private Long totalPages;
    private Long size;
    private Long number;
    
    // Construtor para mapear a Page do Spring Data para este modelo
    public PageModel(org.springframework.data.domain.Page<T> page) {
        this.content = page.getContent();
        this.totalElements = page.getTotalElements();
        this.totalPages = (long) page.getTotalPages();
        this.size = (long) page.getSize();
        this.number = (long) page.getNumber();
    }
    
}