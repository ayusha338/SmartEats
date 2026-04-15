package com.smarteats.user.repository;

//import org.springframework.stereotype.Repository;
//
//@Repository
//public class UserRepository {
//
//    public String findById(Long id){
//        return "User" + id;
//    }
//}

import com.smarteats.user.entity.Role;
import com.smarteats.user.entity.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>{

    // Derived query — Spring generates SQL from method name
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Only active users — used everywhere instead of findById
    Optional<User> findByIdAndActiveTrue(Long id);

    // Paginated list of active users by role
    Page<User> findByRoleAndActiveTrue(Role role, Pageable pageable);

    // JPQL — query is written in terms of entity/field names, not table/column names
    @Query("SELECT u FROM User u WHERE u.active=true and u.name like %:name%")
    List<User> searchByName(@Param("name") String name);

    @Query(value = "SELECT COUNT(*) FROM users where role = :role and active =1", nativeQuery = true)
    long countActiveByRole(@Param("role") String role);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE User u SET u.active=false where u.id = :id")
    int deactivateUser(@Param("id") Long id);
}
