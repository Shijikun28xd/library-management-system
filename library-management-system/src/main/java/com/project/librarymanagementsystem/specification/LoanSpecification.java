package com.project.librarymanagementsystem.specification;

import org.springframework.data.jpa.domain.Specification;

import com.project.librarymanagementsystem.dto.LoanSearchRequest;
import com.project.librarymanagementsystem.entity.Loan;

import jakarta.persistence.criteria.Predicate;

// Construye filtros dinámicos para las búsquedas de Loan
public class LoanSpecification {

    // Crea una Specification según los filtros recibidos
    public static Specification<Loan> withFilters(
            LoanSearchRequest request) {

        return (root, query, criteriaBuilder) -> {

            // Condición inicial: no filtra nada
            Predicate predicate =
                    criteriaBuilder.conjunction();

            // Filtrar por usuario
            if (request.getUserId() != null) {

                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.equal(
                                root.get("user").get("id"),
                                request.getUserId()
                        )
                );
            }

            // Filtrar por libro
            if (request.getBookId() != null) {

                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.equal(
                                root.get("book").get("id"),
                                request.getBookId()
                        )
                );
            }

            // Filtrar desde una fecha
            if (request.getFrom() != null) {

                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("loanDate"),
                                request.getFrom()
                        )
                );
            }

            // Filtrar hasta una fecha
            if (request.getTo() != null) {

                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.lessThanOrEqualTo(
                                root.get("loanDate"),
                                request.getTo()
                        )
                );
            }

            // Devuelve todas las condiciones construidas
            return predicate;
        };
    }
}