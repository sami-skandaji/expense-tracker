package com.expensetracker.expense.expenses;

import com.expensetracker.expense.expenses.dto.CreateExpenseRequest;
import com.expensetracker.expense.expenses.dto.ExpensePage;
import com.expensetracker.expense.expenses.dto.ExpenseResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse create(@AuthenticationPrincipal Jwt jwt,
                                  @Valid @RequestBody CreateExpenseRequest request) {
        return ExpenseResponse.from(expenseService.create(userId(jwt), request));
    }

    @GetMapping
    public ExpensePage list(@AuthenticationPrincipal Jwt jwt,
                            @RequestParam(name = "category_id", required = false) UUID categoryId,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "20") int size) {
        return expenseService.list(userId(jwt), categoryId, from, to, page, size);
    }

    @GetMapping("/{id}")
    public ExpenseResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return ExpenseResponse.from(expenseService.get(userId(jwt), id));
    }

    // L'identité de l'utilisateur vient UNIQUEMENT du JWT vérifié
    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}