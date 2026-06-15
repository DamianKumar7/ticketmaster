package com.example.event_service.Service;

import com.example.event_service.DTO.CreateUserRequestDTO;
import com.example.event_service.DTO.LoginRequestDTO;
import com.example.event_service.DTO.UserResponseDTO;
import com.example.event_service.Entity.User;
import com.example.event_service.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    UserRepository userRepository;

    public UserResponseDTO createUser(CreateUserRequestDTO createUserRequest) {
        userRepository.findByEmail(createUserRequest.getEmail()).ifPresent(user -> {
            throw new IllegalArgumentException("User already exists with this email");
        });

        User user = new User();
        user.setFullName(createUserRequest.getFullName());
        user.setEmail(createUserRequest.getEmail());
        user.setPhoneNumber(createUserRequest.getPhoneNumber());
        user.setPassword(createUserRequest.getPassword());
        user.setRole(createUserRequest.getRole());

        return buildUserResponse(userRepository.save(user));
    }

    public UserResponseDTO signIn(LoginRequestDTO loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!user.getPassword().equals(loginRequest.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return buildUserResponse(user);
    }

    public UserResponseDTO getUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("No user found"));

        return buildUserResponse(user);
    }

    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::buildUserResponse)
                .toList();
    }

    private UserResponseDTO buildUserResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole()
        );
    }
}
