package com.site.auth_service.service;

import com.site.auth_service.dto.UserResponse;
import com.site.auth_service.model.Role;
import com.site.auth_service.model.User;
import com.site.auth_service.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll(Sort.by("id")).stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse setActive(Long userId, boolean active, Long adminId) {
        User user = findUser(userId);
        preventSelfChange(userId, adminId);
        user.setActive(active);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse setRole(Long userId, Role role, Long adminId) {
        User user = findUser(userId);
        preventSelfChange(userId, adminId);
        user.setRole(role);
        return UserResponse.from(userRepository.save(user));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    // An admin can't lock themselves out or remove their own admin role
    private void preventSelfChange(Long userId, Long adminId) {
        if (userId.equals(adminId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "You cannot change your own account status or role");
        }
    }
}