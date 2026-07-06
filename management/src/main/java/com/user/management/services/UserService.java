package com.user.management.services;

import com.user.management.entities.User;
import com.user.management.models.UserCreateRequest;
import com.user.management.models.UserDto;
import com.user.management.models.UserFilter;
import com.user.management.models.UserUpdateRequest;
import com.user.management.repositories.UserRepository;
import com.user.management.specification.UserSpecification;
import com.user.management.utils.exceptions.definitions.DuplicateResourceException;
import com.user.management.utils.exceptions.definitions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.default-password}")
    private String defaultPassword;

    public Page<UserDto> getAllUsers(UserFilter filter, Pageable pageable) {
        Page<User> users = userRepository.findAll(UserSpecification.findFilter(filter), pageable);

        return users.map(this::mapToDto);
    }

    private UserDto mapToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .role(user.getRole())
                .status(user.getStatus())
                .build();
    }

    public UserDto getUserById(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToDto(user);
    }

    public UserDto insertUser(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists: " + request.getUsername());
        }
        User user = User.builder()
                .username(request.getUsername())
                .name(request.getName())
                .password(passwordEncoder.encode(defaultPassword))
                .role(request.getRole() != null ? request.getRole() : "user")
                .status(1)
                .build();

        User saved = userRepository.save(user);
        return mapToDto(saved);
    }

    public UserDto updateUser(Integer id, UserUpdateRequest request) {
        User data = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        data.setName(request.getName() != null ? request.getName() : data.getName());
        data.setStatus(request.getStatus() != null ? request.getStatus() : data.getStatus());
        User saved = userRepository.save(data);
        return mapToDto(saved);
    }

    public void deleteUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        userRepository.delete(user);
    }

}
