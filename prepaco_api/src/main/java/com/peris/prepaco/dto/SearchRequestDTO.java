package com.peris.prepaco.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Requête de recherche paginée et dynamique.
 */
@Getter
@Setter
public class SearchRequestDTO {
    private int page = 0;
    private int size = 20;
    private String sortField = "id";
    private String sortOrder = "DESC";
    private List<SearchCriteria> searchCriteria = new ArrayList<>();
}
