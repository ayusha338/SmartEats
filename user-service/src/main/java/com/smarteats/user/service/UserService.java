package com.smarteats.user.service;

import com.smarteats.commons.exception.DuplicateResourceException;
import com.smarteats.commons.exception.ResourceNotFoundException;
import com.smarteats.user.dto.RegisterRequest;
import com.smarteats.user.dto.UpdateUserRequest;
import com.smarteats.user.dto.UserResponse;
import com.smarteats.user.entity.User;
import com.smarteats.user.mapper.UserMapper;
import com.smarteats.user.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.smarteats.user.entity.Role;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder ){
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse getById(Long id){
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(()-> new ResourceNotFoundException("User","id",id));
        return userMapper.toResponse(user);
    }

    public UserResponse getByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return userMapper.toResponse(user);
    }

    public Page<UserResponse> getCustomers(int page, int size) {
        return userRepository
                .findByRoleAndActiveTrue(
                        Role.CUSTOMER,
                        PageRequest.of(page, size, Sort.by("name").ascending()))
                .map(userMapper::toResponse);   // Page.map — transforms without unwrapping
    }

    // --- WRITE operations (override to readOnly = false) ---

    @Transactional          // overrides class-level readOnly = true
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User", "email", request.email());
        }

        User user = new User(
                request.name(),
                request.email(),
                passwordEncoder.encode(request.password()),   // never store plain text
                Role.CUSTOMER
        );

        User saved = userRepository.save(user);
        return userMapper.toResponse(saved);
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (request.name() != null) {
            user.setName(request.name());
        }

        // No explicit save() needed — dirty checking handles it
        return userMapper.toResponse(user);
    }

    @Transactional
    public void deactivate(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User", "id", id);
        }
        userRepository.deactivateUser(id);
    }


}
