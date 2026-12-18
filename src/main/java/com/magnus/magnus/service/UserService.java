
package com.magnus.magnus.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.magnus.magnus.entity.User;
import com.magnus.magnus.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // Save or update user securely
    public User saveUser(User user) {

        if (user.getId() != null) {

            User existingUser = userRepository.findById(user.getId())
                    .orElse(null);

            if (existingUser != null) {

                // Preserve old password if edit form is blank
                if (user.getPassword() == null
                        || user.getPassword().trim().isEmpty()) {

                    user.setPassword(existingUser.getPassword());

                } else if (!isBCryptPassword(user.getPassword())) {

                    user.setPassword(
                            passwordEncoder.encode(user.getPassword()));
                }
            }

        } else {

            // Hash password for a new user
            if (user.getPassword() != null
                    && !user.getPassword().trim().isEmpty()
                    && !isBCryptPassword(user.getPassword())) {

                user.setPassword(
                        passwordEncoder.encode(user.getPassword()));
            }
        }

        return userRepository.save(user);
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get user by ID
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // Get user by email
    public Optional<User> getUserByEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }

        return userRepository.findByEmailIgnoreCase(email.trim());
    }

    // Check duplicate email
    public boolean isEmailAlreadyExists(String email) {

        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        return userRepository.existsByEmailIgnoreCase(email.trim());
    }

    // Search users
    public List<User> searchUsers(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllUsers();
        }

        String search = keyword.trim();

        return userRepository
                .findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        search, search);
    }

    // Delete user
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    // Change password after verifying current password
    @Transactional
    public boolean changePassword(
            String email,
            String currentPassword,
            String newPassword) {

        if (currentPassword == null || newPassword == null
                || newPassword.length() < 8
                || currentPassword.equals(newPassword)) {
            return false;
        }

        Optional<User> optionalUser = getUserByEmail(email);

        if (optionalUser.isEmpty()) {
            return false;
        }

        User user = optionalUser.get();
        String storedPassword = user.getPassword();

        if (storedPassword == null) {
            return false;
        }

        boolean passwordMatches;

        if (isBCryptPassword(storedPassword)) {

            passwordMatches = passwordEncoder.matches(
                    currentPassword, storedPassword);

        } else {

            // Support accounts created before BCrypt was introduced
            passwordMatches = storedPassword.equals(currentPassword);
        }

        if (!passwordMatches) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return true;
    }

    // Admin reset password
    @Transactional
    public boolean adminResetPassword(
            String email,
            String newPassword) {

        if (email == null || email.trim().isEmpty()
                || newPassword == null || newPassword.length() < 8) {
            return false;
        }

        Optional<User> optionalUser =
                userRepository.findByEmailIgnoreCase(email.trim());

        if (optionalUser.isEmpty()) {
            return false;
        }

        User user = optionalUser.get();

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return true;
    }

    // Identify BCrypt-hashed passwords
    private boolean isBCryptPassword(String password) {

        return password != null
                && (password.startsWith("$2a$")
                || password.startsWith("$2b$")
                || password.startsWith("$2y$"));
    }
}
