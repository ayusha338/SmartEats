package com.smarteats.user.entity;

import com.fasterxml.jackson.databind.ser.Serializers;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_email", columnList = "email")  // fast lookup by email
})
public class User extends BaseEntity {

    @NotBlank(message = "Name is required")
    @Size(min=2, max = 100)
    @Column(nullable = false, length = 100)
    private String name ;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(nullable = false, length = 150, unique = true)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean active = true;

    protected User(){

    }
    public User(String name, String email, String passwordHash, Role role){
        this.name= name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }

    // Setters for mutable fields only

    public void setName(String name)
    { this.name = name; }
    public void setActive(boolean active) { this.active = active; }
}
