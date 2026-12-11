package com.expensetracker.expense.expenses;

import com.expensetracker.expense.category.Category;
import com.expensetracker.expense.category.CategoryNotFoundException;
import com.expensetracker.expense.category.CategoryRepository;
import com.expensetracker.expense.expenses.dto.CreateExpenseRequest;
import com.expensetracker.expense.expenses.dto.ExpensePage;
import com.expensetracker.expense.expenses.dto.ExpenseResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ExpenseService {

    private static final String DEFAULT_CURRENCY = "TND";
    private static final int MAX_PAGE_SIZE = 100;

    private final ExpenseRepository expenses;
    private final CategoryRepository categories;
    private final EntityManager entityManager;

    public ExpenseService(ExpenseRepository expenses, CategoryRepository categories, EntityManager entityManager) {
        this.expenses = expenses;
        this.categories = categories;
        this.entityManager = entityManager;
    }

    @Transactional
    public Expense create(UUID userId, CreateExpenseRequest request) {
        findOwnedCategory(userId, request.categoryId());

        Expense expense = new Expense(
                userId,
                request.categoryId(),
                request.amount().setScale(3, RoundingMode.UNNECESSARY),
                request.currency() != null ? request.currency() : DEFAULT_CURRENCY,
                request.expenseDate() != null ? request.expenseDate() : LocalDate.now(),
                blankToNull(request.description()),
                blankToNull(request.merchant()),
                request.paymentMethod() != null ? request.paymentMethod() : PaymentMethod.CASH);

        return expenses.save(expense);
    }

    @Transactional(readOnly = true)
    public Expense get(UUID userId, UUID expenseId) {
        return expenses.findByIdAndUserIdAndDeletedAtIsNull(expenseId, userId)
                .orElseThrow(ExpenseNotFoundException::new);
    }

    @Transactional(readOnly = true)
    public ExpensePage list(UUID userId, UUID categoryId, LocalDate from, LocalDate to, int page, int size) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidDateRangeException();
        }
        // Filtrer sur une catégorie principale inclut ses sous-catégories
        List<UUID> filterIds = categoryId != null ? categoryWithSubcategories(userId, categoryId) : null;

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Specification<Expense> spec = (root, query, cb) ->
                cb.and(filters(root, cb, userId, filterIds, from, to).toArray(Predicate[]::new));

        Page<Expense> result = expenses.findAll(spec, PageRequest.of(safePage, safeSize,
                Sort.by(Sort.Order.desc("expenseDate"), Sort.Order.desc("createdAt"))));

        return new ExpensePage(
                result.getContent().stream().map(ExpenseResponse::from).toList(),
                safePage,
                safeSize,
                result.getTotalElements(),
                totalAmount(userId, filterIds, from, to));
    }
    private BigDecimal totalAmount(UUID userId, List<UUID> categoryIds, LocalDate from, LocalDate to) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<BigDecimal> query = cb.createQuery(BigDecimal.class);
        Root<Expense> root = query.from(Expense.class);
        query.select(cb.coalesce(cb.sum(root.<BigDecimal>get("amount")), BigDecimal.ZERO))
                .where(filters(root, cb, userId, categoryIds, from, to).toArray(Predicate[]::new));
        return entityManager.createQuery(query).getSingleResult().setScale(3, RoundingMode.UNNECESSARY);
    }

    private static List<Predicate> filters(Root<Expense> root, CriteriaBuilder cb, UUID userId,
                                           List<UUID> categoryIds, LocalDate from, LocalDate to) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("userId"), userId));   // toujours : ses dépenses uniquement
        predicates.add(cb.isNull(root.get("deletedAt")));       // toujours : pas les dépenses supprimées
        if (categoryIds != null) {
            predicates.add(root.get("categoryId").in(categoryIds));
        }
        if (from != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("expenseDate"), from));
        }
        if (to != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("expenseDate"), to));
        }
        return predicates;
    }

    private List<UUID> categoryWithSubcategories(UUID userId, UUID categoryId) {
        findOwnedCategory(userId, categoryId);
        List<UUID> ids = new ArrayList<>();
        ids.add(categoryId);
        categories.findByParentIdAndDeletedAtIsNull(categoryId)
                .forEach(child -> ids.add(child.getId()));
        return ids;
    }

    private Category findOwnedCategory(UUID userId, UUID categoryId) {
        return categories.findByIdAndUserIdAndDeletedAtIsNull(categoryId, userId)
                .orElseThrow(CategoryNotFoundException::new);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}