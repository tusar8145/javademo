package com.example.demo.common;

import java.util.List;
import org.springframework.data.domain.Page;

// Pagination er response. Sob list API ei ek rokom JSON dey:
// { "content": [...], "page": 0, "size": 20, "totalElements": 45, "totalPages": 3 }
// page 0 theke shuru. Shesh page = totalPages - 1.
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    // Ek page e max 100 ta. Seema na thakle keu size=1000000 dile sob data ek sathe chole jabe.
    public static final int MAX_SIZE = 100;

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
