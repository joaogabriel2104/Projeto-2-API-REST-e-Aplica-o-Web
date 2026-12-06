package com.projeto2.api_ataques.dto;

import java.util.List;

public record PaginaResposta<T>(
        List<T> content,
        int number,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last) {
}
