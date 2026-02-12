package com.campus.running.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    
    private List<T> list;
    private Long total;
    private Integer page;
    private Integer size;
    
    public static <T> PageResponse<T> of(List<T> list, Long total, Integer page, Integer size) {
        return new PageResponse<>(list, total, page, size);
    }
}
