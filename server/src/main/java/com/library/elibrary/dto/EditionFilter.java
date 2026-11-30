package com.library.elibrary.dto;

public record EditionFilter(
        String search,
        Long genreId,
        Integer yearFrom,
        Integer yearTo,
        Double minRating
) {
    public static EditionFilter empty(){
        return new EditionFilter(null, null, null, null, null);
    }
}
