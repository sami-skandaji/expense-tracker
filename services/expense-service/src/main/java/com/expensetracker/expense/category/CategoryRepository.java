package com.expensetracker.expense.category;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    List<Category> findByUserIdAndDeletedAtIsNullOrderByNameAsc(UUID userId);

    Optional<Category> findByIdAndUserIdAndDeletedAtIsNull(UUID id, UUID userId);

    List<Category> findByParentIdAndDeletedAtIsNull(UUID parentId);

    boolean existsByUserIdAndParentIdAndNameIgnoreCaseAndDeletedAtIsNull(
            UUID userId, UUID parentId, String name);

    boolean existsByUserIdAndParentIdAndNameIgnoreCaseAndDeletedAtIsNullAndIdNot(
            UUID userId, UUID parentId, String name, UUID id);
}
