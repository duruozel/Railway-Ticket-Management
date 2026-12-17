package com.duru.railway.dataaccess;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.duru.railway.model.Role;
import com.duru.railway.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleOrderByFirstNameAsc(Role role);
}
