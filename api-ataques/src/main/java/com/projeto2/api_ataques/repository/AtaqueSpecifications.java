package com.projeto2.api_ataques.repository;

import com.projeto2.api_ataques.dto.AtaqueFiltro;
import com.projeto2.api_ataques.model.AtaqueCibernetico;
import com.projeto2.api_ataques.model.AtaqueExclusao;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

public final class AtaqueSpecifications {
    private AtaqueSpecifications() {
    }

    public static Specification<AtaqueCibernetico> comFiltros(AtaqueFiltro filtro) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicados = new ArrayList<>();

            Subquery<Long> idsExcluidos = query.subquery(Long.class);
            Root<AtaqueExclusao> exclusao = idsExcluidos.from(AtaqueExclusao.class);
            idsExcluidos.select(exclusao.<Long>get("ataqueId"));
            predicados.add(criteriaBuilder.not(root.<Long>get("id").in(idsExcluidos)));

            adicionarTexto(predicados, root, criteriaBuilder, "attackType", filtro.attackType());
            adicionarTexto(predicados, root, criteriaBuilder, "protocol", filtro.protocol());
            adicionarTexto(predicados, root, criteriaBuilder, "severityLevel", filtro.severityLevel());
            adicionarTexto(predicados, root, criteriaBuilder, "actionTaken", filtro.actionTaken());
            adicionarTexto(predicados, root, criteriaBuilder, "sourceIpAddress", filtro.sourceIpAddress());
            adicionarTexto(predicados, root, criteriaBuilder, "destinationIpAddress", filtro.destinationIpAddress());

            if (filtro.minAnomalyScore() != null) {
                predicados.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.<Double>get("anomalyScores"), filtro.minAnomalyScore()));
            }
            if (filtro.maxAnomalyScore() != null) {
                predicados.add(criteriaBuilder.lessThanOrEqualTo(
                        root.<Double>get("anomalyScores"), filtro.maxAnomalyScore()));
            }
            if (filtro.timestampFrom() != null) {
                predicados.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("timestamp"), filtro.timestampFrom()));
            }
            if (filtro.timestampTo() != null) {
                predicados.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("timestamp"), filtro.timestampTo()));
            }

            return criteriaBuilder.and(predicados.toArray(Predicate[]::new));
        };
    }

    private static void adicionarTexto(
            List<Predicate> predicados,
            Root<AtaqueCibernetico> root,
            jakarta.persistence.criteria.CriteriaBuilder criteriaBuilder,
            String campo,
            String valor) {
        if (valor != null && !valor.isBlank()) {
            String termo = "%" + valor.trim().toLowerCase(Locale.ROOT) + "%";
            predicados.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.<String>get(campo)), termo));
        }
    }
}