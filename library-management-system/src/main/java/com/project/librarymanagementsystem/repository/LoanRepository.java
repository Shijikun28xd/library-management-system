package com.project.librarymanagementsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.project.librarymanagementsystem.entity.Book;
import com.project.librarymanagementsystem.entity.Loan;
import com.project.librarymanagementsystem.entity.User;

public interface LoanRepository extends JpaRepository<Loan, Long>, JpaSpecificationExecutor<Loan> {

List<Loan> findByUser(User user);

boolean existsByUserAndBookAndReturnDateIsNull(User user, Book book);

}