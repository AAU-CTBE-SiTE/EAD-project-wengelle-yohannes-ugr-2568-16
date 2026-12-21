package com.site.category_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "categories")
@Getter
@Setter
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    // true = one of the shared defaults (Food, Transport, ...)
    @Column(nullable = false)
    private boolean isDefault;

    // null = shared default; otherwise the ID of the user who created it
    private Long userId;
}