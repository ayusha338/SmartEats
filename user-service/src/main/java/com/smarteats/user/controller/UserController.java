package com.smarteats.user.controller;

import com.smarteats.commons.dto.ApiResponse;
import com.smarteats.commons.dto.PagedResponse;
import com.smarteats.user.dto.RegisterRequest;
import com.smarteats.user.dto.UpdateUserRequest;
import com.smarteats.user.dto.UserResponse;
import com.smarteats.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.smarteats.user.config.AppProperties;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    private final AppProperties appProperties;

    UserController(UserService userService, AppProperties appProperties) {
        this.userService = userService;
        this.appProperties = appProperties;
    }

    @GetMapping("{id}")
    ApiResponse<UserResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(userService.getById(id));
    }

    @GetMapping("/by-email")
    public ApiResponse<UserResponse> getByEmail(@RequestParam String email) {
        return ApiResponse.success(userService.getByEmail(email));
    }

    @GetMapping("/customers")
    public ApiResponse<PagedResponse<UserResponse>> getCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size) {
        int pageSize = (size != null)
                ? Math.min(size, appProperties.getPagination().getMaxPageSize())
                : appProperties.getPagination().getDefaultPageSize();
        Page<UserResponse> result = userService.getCustomers(page, pageSize);
        return ApiResponse.success(new PagedResponse<>(result));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(userService.register(request));
    }

    @PatchMapping("/{id}")
    public ApiResponse<UserResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        return ApiResponse.success(userService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        userService.deactivate(id);
    }

}
