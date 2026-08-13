package com.peris.prepaco.dao.impl;

import com.peris.prepaco.dto.SearchCriteria;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation générique de {@link Specification} permettant de construire
 * des requêtes JPA dynamiques à partir d'un {@link SearchCriteria}.
 *
 * <p>Supporte les types : {@code String} (LIKE), {@code List} (IN),
 * {@code LocalDateTime} (range journalier), et toute valeur scalaire (égalité).</p>
 *
 * <p>Préfixe {@code DATE_} sur la clé → parse automatique de la valeur en {@link LocalDateTime}.</p>
 */
public class SearchSpecification<T> implements Specification<T> {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;

    private final SearchCriteria criteria;

    public SearchSpecification(SearchCriteria criteria) {
        this.criteria = criteria;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public Predicate toPredicate(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        if (query != null && !Long.class.equals(query.getResultType())) {
            query.distinct(true);
        }
        // Nettoyer le préfixe DATE_
        String key = criteria.getKey().replace("DATE_", "");
        
        // Mappage automatique des alias de champs pour l'entité Question
        if ("content".equalsIgnoreCase(key) && root.getJavaType().getSimpleName().equalsIgnoreCase("Question")) {
            key = "question";
        }
        if ("explanation".equalsIgnoreCase(key) && root.getJavaType().getSimpleName().equalsIgnoreCase("Question")) {
            key = "comment";
        }

        Path path = getPathFromKey(key, root);

        if (path == null) return cb.conjunction();

        Object value = criteria.getValue();

        if (value == null) {
            return cb.isNull(path);
        }

        // ── Cas Boolean : gérer NULL-as-false pour les questions non initialisées
        if (value instanceof Boolean boolVal) {
            if (boolVal) {
                return cb.equal(path, Boolean.TRUE);
            } else {
                // validated = false  OU  validated IS NULL (anciens enregistrements)
                return cb.or(cb.equal(path, Boolean.FALSE), cb.isNull(path));
            }
        }

        if (value instanceof String str) {
            return cb.like(cb.lower(path.as(String.class)), "%" + str.toLowerCase() + "%");
        }
        if (value instanceof List<?> list) {
            return path.in(list);
        }
        if (value instanceof LocalDateTime ldt) {
            // Range : [ldt, ldt + 1 jour[
            return cb.and(
                cb.greaterThanOrEqualTo(path, ldt),
                cb.lessThan(path, ldt.plusDays(1))
            );
        }
        return cb.equal(path, value);
    }

    @SuppressWarnings("rawtypes")
    private <E> Path getPathFromKey(String key, Root<E> root) {
        try {
            if (key.contains(".")) {
                String[] parts = key.split("\\.");
                Join<?, ?> join = root.join(parts[0]);
                Path<?> p = join.get(parts[1]);
                for (int i = 2; i < parts.length; i++) {
                    p = p.get(parts[i]);
                }
                return p;
            }
            return root.get(key);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Construit une {@link Specification} combinée (AND) directement depuis
     * une liste de {@link com.peris.prepaco.dto.SearchCriteria}.
     *
     * <p>Cette méthode est préférable à {@code andSpecification()} car elle évite
     * les problèmes d'inférence de type Java 25 liés aux références de constructeur
     * générique ({@code SearchSpecification::new} → inferré en {@code Object}).</p>
     *
     * @param <T>          type de l'entité JPA ciblée
     * @param criteriaList liste des critères de recherche
     * @return {@link Optional} contenant la spec combinée, ou vide si la liste est vide
     */
    public static <T> Optional<Specification<T>> fromCriteria(
            List<com.peris.prepaco.dto.SearchCriteria> criteriaList) {
        if (criteriaList == null || criteriaList.isEmpty()) return Optional.empty();
        Specification<T> combined = null;
        for (com.peris.prepaco.dto.SearchCriteria c : criteriaList) {
            Specification<T> spec = new SearchSpecification<>(c);
            combined = (combined == null) ? Specification.where(spec) : combined.and(spec);
        }
        return Optional.ofNullable(combined);
    }

    /**
     * Combine une liste de spécifications existantes avec AND.
     * Utilise un wildcard borné pour compatibilité avec l'inféreur de types Java 25.
     */
    public static <T> Optional<Specification<T>> andSpecification(
            List<? extends Specification<T>> criteria) {
        var itr = criteria.iterator();
        if (itr.hasNext()) {
            Specification<T> spec = Specification.where(itr.next());
            while (itr.hasNext()) {
                spec = spec.and(itr.next());
            }
            return Optional.of(spec);
        }
        return Optional.empty();
    }
}
