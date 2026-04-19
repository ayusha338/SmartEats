package com.smarteats.commons.dto;

import lombok.Getter;

import java.util.List;
import org.springframework.data.domain.Page;

@Getter
public record PagedResponse<T> (
    List<T> content,
    int page,
    int size,
    long totalElements,
    int totalPages,
    boolean last
){
    // Built directly from Spring's Page object — no manual mapping needed
    public PagedResponse(Page<T> pageResult) {
//        this.content = page.getContent();
//        this.page = page.getNumber();
//        this.size = page.getSize();
//        this.totalElements = page.getTotalElements();
//        this.totalPages = page.getTotalPages();
//        this.last = page.isLast();

        this(
                pageResult.getContent(),
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.isLast()
        );
    }
}