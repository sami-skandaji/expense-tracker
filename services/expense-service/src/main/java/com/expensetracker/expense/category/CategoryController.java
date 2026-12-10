package com.expensetracker.expense.category;

import com.expensetracker.expense.category.dto.CategoryResponse;
import com.expensetracker.expense.category.dto.CategoryTreeResponse;
import com.expensetracker.expense.category.dto.CreateCategoryRequest;
import com.expensetracker.expense.category.dto.UpdateCategoryRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryTreeResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return categoryService.listTree(userId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@AuthenticationPrincipal Jwt jwt,
                                   @Valid @RequestBody CreateCategoryRequest request) {
        return CategoryResponse.from(categoryService.create(userId(jwt), request));
    }

    @PutMapping("/{id}")
    public CategoryResponse update(@AuthenticationPrincipal Jwt jwt,
                                   @PathVariable UUID id,
                                   @Valid @RequestBody UpdateCategoryRequest request) {
        return CategoryResponse.from(categoryService.update(userId(jwt), id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        categoryService.delete(userId(jwt), id);
    }

    // L'identité de l'utilisateur vient UNIQUEMENT du JWT vérifié, jamais du corps de la requête
    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}