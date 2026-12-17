package com.duru.railway.business.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.duru.railway.business.UserService;
import com.duru.railway.business.exception.EmailAlreadyExistsException;
import com.duru.railway.dataaccess.UserRepository;
import com.duru.railway.dto.RegisterRequest;
import com.duru.railway.dto.UserResponse;
import com.duru.railway.model.Role;
import com.duru.railway.model.User;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        // Kayıt sayfasından gelen herkes yolcu olur
        return createUser(request, Role.PASSENGER);
    }

    @Override
    public UserResponse createAdmin(RegisterRequest request) {
        // Sadece admin paneli çağırabilir (SecurityConfig: /api/admin/** -> ADMIN)
        return createUser(request, Role.ADMIN);
    }

    @Override
    public List<UserResponse> getAdmins() {
        List<UserResponse> result = new ArrayList<>();
        for (User user : userRepository.findByRoleOrderByFirstNameAsc(Role.ADMIN)) {
            result.add(UserResponse.from(user));
        }
        return result;
    }

    // Yolcu ve admin oluşturma aynı kurallarla yapılır, sadece rol farklıdır
    private UserResponse createUser(RegisterRequest request, Role role) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        User user = new User(
                request.firstName().trim(),
                request.lastName().trim(),
                email,
                passwordEncoder.encode(request.password()),
                role);

        return UserResponse.from(userRepository.save(user));
    }

    @Override
    public UserResponse getByEmail(String email) {
        User user = userRepository.findByEmail(email);
        return UserResponse.from(user);
    }
}
