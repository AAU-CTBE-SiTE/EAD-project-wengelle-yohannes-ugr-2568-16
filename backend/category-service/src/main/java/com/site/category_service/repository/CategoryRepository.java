package com.site.category_service.repository;

import com.site.category_service.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // What a user can see: all defaults + their own custom categories
    @Query("""
           select c from Category c
           where c.userId is null or c.userId = :userId
           order by c.isDefault desc, c.name asc
           """)
    List<Category> findVisibleTo(@Param("userId") Long userId);

    // One category, only if this user can see it
    @Query("""
           select c from Category c
           where c.id = :id and (c.userId is null or c.userId = :userId)
           """)
    Optional<Category> findVisibleById(@Param("id") Long id, @Param("userId") Long userId);

    // Name already used among the defaults or this user's own categories?
    // excludeId: the category being edited (so it doesn't clash with itself)
    @Query("""
           select count(c) > 0 from Category c
           where lower(c.name) = lower(:name)
             and (c.userId is null or c.userId = :userId)
             and (:excludeId is null or c.id <> :excludeId)
           """)
    boolean isNameTakenFor(@Param("name") String name,
                           @Param("userId") Long userId,
                           @Param("excludeId") Long excludeId);

    // For new defaults (admin): the name must not clash with ANY category
    @Query("""
           select count(c) > 0 from Category c
           where lower(c.name) = lower(:name)
             and (:excludeId is null or c.id <> :excludeId)
           """)
    boolean isNameTakenAnywhere(@Param("name") String name,
                                @Param("excludeId") Long excludeId);

    // Only the defaults
    List<Category> findByIsDefaultTrueOrderByNameAsc();

    // Used by the seeder to find a default by name
    Optional<Category> findByNameAndUserIdIsNull(String name);
}