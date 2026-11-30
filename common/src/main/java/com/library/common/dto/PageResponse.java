package com.library.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PageResponse<T> (
        List<T> content,
        PageMetadata page
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PageMetadata(
            int size,
            int number,
            long totalElements,
            int totalPages
    ){}

    // Хелперы, чтобы не переписывать MainController
    public long totalElements() { return page != null ? page.totalElements() : 0; }
    public int totalPages()    { return page != null ? page.totalPages() : 0; }
    public int number()        { return page != null ? page.number() : 0; }
    public int size()          { return page != null ? page.size() : 0; }
}