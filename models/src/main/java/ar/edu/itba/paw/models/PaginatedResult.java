package ar.edu.itba.paw.models;

import java.util.List;

public record PaginatedResult<T>(List<T> results, int totalPages, int pageSize, int currentPage, int firstPage) {
}
