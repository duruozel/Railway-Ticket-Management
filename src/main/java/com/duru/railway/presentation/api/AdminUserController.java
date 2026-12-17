package com.duru.railway.presentation.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.duru.railway.business.UserService;
import com.duru.railway.dto.RegisterRequest;
import com.duru.railway.dto.UserResponse;

import jakarta.validation.Valid;

// Adminlerin yeni admin hesabı açtığı uç. /api/admin/** altında olduğu için sadece ADMIN erişebilir.
@RestController
@RequestMapping("/api/admin/admins")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> getAll() {
        return userService.getAdmins();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody RegisterRequest request) {
        return userService.createAdmin(request);
    }
}
