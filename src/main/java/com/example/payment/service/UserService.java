package com.example.payment.service;

import com.example.payment.dto.UserForm;
import com.example.payment.entity.Role;
import com.example.payment.entity.User;
import com.example.payment.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> findAll() {
        return userRepository.findAll(Sort.by("id"));
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unknown user"));
    }

    @Transactional
    public User create(UserForm form) {
        String username = form.getUsername().trim();
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("The username \"" + username + "\" is already used.");
        }
        if (form.getPassword() == null || form.getPassword().length() < 6) {
            throw new BusinessException("The password must have at least 6 characters.");
        }

        User user = new User();
        user.setUsername(username);
        user.setFullName(form.getFullName().trim());
        user.setEmail(emptyToNull(form.getEmail()));
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(form.getRole());
        user.setActive(form.isActive());
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    @Transactional
    public User update(Long id, UserForm form, String currentUsername) {
        User user = getById(id);
        boolean editingMyself = user.getUsername().equals(currentUsername);

        if (editingMyself && form.getRole() != Role.ADMIN) {
            throw new BusinessException("You cannot remove the administrator role from your own account.");
        }
        if (editingMyself && !form.isActive()) {
            throw new BusinessException("You cannot deactivate your own account.");
        }

        // the username is not changed after creation
        user.setFullName(form.getFullName().trim());
        user.setEmail(emptyToNull(form.getEmail()));
        user.setRole(form.getRole());
        user.setActive(form.isActive());

        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            if (form.getPassword().length() < 6) {
                throw new BusinessException("The password must have at least 6 characters.");
            }
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        }
        return userRepository.save(user);
    }

    @Transactional
    public User toggleActive(Long id, String currentUsername) {
        User user = getById(id);
        if (user.getUsername().equals(currentUsername)) {
            throw new BusinessException("You cannot deactivate your own account.");
        }
        user.setActive(!user.isActive());
        return userRepository.save(user);
    }

    public UserForm toForm(User user) {
        UserForm form = new UserForm();
        form.setId(user.getId());
        form.setUsername(user.getUsername());
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        form.setRole(user.getRole());
        form.setActive(user.isActive());
        return form;
    }

    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
