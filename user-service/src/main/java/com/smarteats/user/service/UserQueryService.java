//package com.smarteats.user.service;
//
//import com.smarteats.commons.exception.ResourceNotFoundException;
//import com.smarteats.user.entity.Role;
//import com.smarteats.user.entity.User;
//import com.smarteats.user.repository.UserRepository;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.domain.Sort;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class UserQueryService {
//
//    private final UserRepository userRepository ;
//
//    public UserQueryService(UserRepository userRepository){
//        this.userRepository = userRepository;
//    }
//
//    // findById — throws if not found, never returns null
//    public User getById(Long id){
//        return userRepository.findByIdAndActiveTrue(id).orElseThrow(()-> new ResourceNotFoundException("User","id",id));
//    }
//
//    // findByEmail — used at login
//    public User getByEmail(String email) {
//        return userRepository.findByEmail(email)
//                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
//    }
//
//    // Paginated — page 0, 20 per page, sorted by name ascending
//    public Page<User> getCustomers(int page, int size) {
//        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
//        return userRepository.findByRoleAndActiveTrue(Role.CUSTOMER, pageable);
//    }
//
//    // Search — partial name match
//    public List<User> searchByName(String name) {
//        return userRepository.searchByName(name);
//    }
//
//    // Existence check — registration duplicate guard
//    public boolean emailExists(String email) {
//        return userRepository.existsByEmail(email);
//    }
//
//}
