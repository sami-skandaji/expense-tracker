package com.expensetracker.expense.error;

import com.expensetracker.expense.category.CategoryNameAlreadyUsedException;
import com.expensetracker.expense.category.CategoryNotFoundException;
import com.expensetracker.expense.category.InvalidCategoryHierarchyException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    // 404 : ressource introuvable ou appartenant à un autre utilisateur
    @ExceptionHandler(CategoryNotFoundException.class)
    ProblemDetail handleNotFound(CategoryNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Ressource introuvable", ex.getMessage());
    }

    // 409 : nom déjà utilisé
    @ExceptionHandler(CategoryNameAlreadyUsedException.class)
    ProblemDetail handleConflict(CategoryNameAlreadyUsedException ex) {
        return problem(HttpStatus.CONFLICT, "Nom déjà utilisé", ex.getMessage());
    }

    // 400 : règle métier non respectée
    @ExceptionHandler(InvalidCategoryHierarchyException.class)
    ProblemDetail handleInvalidHierarchy(InvalidCategoryHierarchyException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Hiérarchie invalide", ex.getMessage());
    }

    // 400 : données invalides, avec le détail de chaque champ en erreur
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ProblemDetail problem = ex.getBody();
        problem.setTitle("Données invalides");
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}