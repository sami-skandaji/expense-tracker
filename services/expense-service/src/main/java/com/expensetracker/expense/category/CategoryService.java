package com.expensetracker.expense.category;

import com.expensetracker.expense.category.dto.CategoryTreeResponse;
import com.expensetracker.expense.category.dto.CreateCategoryRequest;
import com.expensetracker.expense.category.dto.UpdateCategoryRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    // L'arbre complet : catégories principales, chacune avec ses sous-catégories
    @Transactional(readOnly = true)
    public List<CategoryTreeResponse> listTree(UUID userId) {
        List<Category> all = categories.findByUserIdAndDeletedAtIsNullOrderByNameAsc(userId);

        Map<UUID, List<Category>> childrenByParent = all.stream()
                .filter(Category::isSubcategory)
                .collect(Collectors.groupingBy(Category::getParentId));

        return all.stream()
                .filter(category -> !category.isSubcategory())
                .map(parent -> CategoryTreeResponse.from(
                        parent, childrenByParent.getOrDefault(parent.getId(), List.of())))
                .toList();
    }

    @Transactional
    public Category create(UUID userId, CreateCategoryRequest request) {
        String name = request.name().trim();
        UUID parentId = request.parentId();

        if (parentId != null) {
            // Le parent doit exister, appartenir à l'utilisateur, et être une catégorie principale
            Category parent = findOwned(userId, parentId);
            if (parent.isSubcategory()) {
                throw new InvalidCategoryHierarchyException();
            }
        }

        if (categories.existsByUserIdAndParentIdAndNameIgnoreCaseAndDeletedAtIsNull(userId, parentId, name)) {
            throw new CategoryNameAlreadyUsedException(name);
        }

        try {
            return categories.saveAndFlush(new Category(userId, parentId, name, request.color()));
        } catch (DataIntegrityViolationException e) {
            // Deux créations simultanées : l'index unique de la base a tranché
            throw new CategoryNameAlreadyUsedException(name);
        }
    }

    @Transactional
    public Category update(UUID userId, UUID categoryId, UpdateCategoryRequest request) {
        Category category = findOwned(userId, categoryId);
        String name = request.name().trim();

        if (categories.existsByUserIdAndParentIdAndNameIgnoreCaseAndDeletedAtIsNullAndIdNot(
                userId, category.getParentId(), name, categoryId)) {
            throw new CategoryNameAlreadyUsedException(name);
        }

        category.update(name, request.color());
        return category;
    }

    @Transactional
    public void delete(UUID userId, UUID categoryId) {
        Category category = findOwned(userId, categoryId);

        // Supprimer une catégorie supprime aussi ses sous-catégories
        categories.findByParentIdAndDeletedAtIsNull(categoryId).forEach(Category::markDeleted);
        category.markDeleted();
    }

    // Retrouve une catégorie active, uniquement si elle appartient à l'utilisateur (protection IDOR)
    private Category findOwned(UUID userId, UUID categoryId) {
        return categories.findByIdAndUserIdAndDeletedAtIsNull(categoryId, userId)
                .orElseThrow(CategoryNotFoundException::new);
    }
}