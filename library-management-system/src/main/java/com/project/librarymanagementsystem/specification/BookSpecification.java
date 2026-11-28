package com.project.librarymanagementsystem.specification;

import org.springframework.data.jpa.domain.Specification;

import com.project.librarymanagementsystem.entity.Book;
import com.project.librarymanagementsystem.entity.enums.Language;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;

public class BookSpecification {
	

	public static Specification<Book> withFilters(
	        String title,
	        Language language,
	        String isbn,
	        Long id) {

	    return (root, query, criteriaBuilder) -> {

	        Predicate predicate =
	                criteriaBuilder.conjunction();

	        // Solo libros activos
	        predicate = criteriaBuilder.and(
	                predicate,
	                criteriaBuilder.isTrue(root.get("active"))
	        );

	        // Aquí va el if del título
	        if (title != null && !title.isBlank()) {

	        	Expression<String> titleExpression =
	        	        criteriaBuilder.lower(root.get("title"));
	        	
	        	Predicate titlePredicate = criteriaBuilder.like(
	        	        titleExpression,
	        	        "%" + title.toLowerCase() + "%"
	        	);
	        	
	        	predicate = criteriaBuilder.and(
	        	        predicate,
	        	        titlePredicate
	        	);

	        }
	        
	        if (language != null) {

	            Predicate languagePredicate = criteriaBuilder.equal(
	                    root.get("language"),
	                    language
	            );

	            predicate = criteriaBuilder.and(
	                    predicate,
	                    languagePredicate
	            );
	        }
	        
	        if (isbn != null && !isbn.isBlank()) {

	            String cleanIsbn = isbn.trim();
	            Predicate isbnPredicate = criteriaBuilder.like(
	                    root.get("isbn"),
	                    "%" + cleanIsbn + "%"
	            );
	            
	            predicate = criteriaBuilder.and(
	                    predicate,
	                    isbnPredicate
	            );

	        }
	        
	        if (id != null) {

	            Predicate idPredicate = criteriaBuilder.equal(
	                    root.get("id"),
	                    id
	            );

	            predicate = criteriaBuilder.and(
	                    predicate,
	                    idPredicate
	            );
	        }

	        return predicate;
	    };
	}
}