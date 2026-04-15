package com.smarteats.user.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@MappedSuperclass        // not a table — just shared fields
@EntityListeners(AuditingEntityListener.class) // enables auto-fill of audit fields
public abstract class BaseEntity {

    @GeneratedValue(strategy = GenerationType.AUTO) // AUTO_INCREMENT in MySQL
    @Id
    private Long id;

    @CreatedDate
    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;  // set once, never changed

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }




}
