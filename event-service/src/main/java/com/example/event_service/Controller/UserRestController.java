package com.example.event_service.Controller;

import com.example.event_service.DTO.CreateUserRequestDTO;
import com.example.event_service.DTO.LoginRequestDTO;
import com.example.event_service.DTO.UserResponseDTO;
import com.example.event_service.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest-users")
public class UserRestController {

    @Autowired
    UserService userService;

    @PostMapping("/create")
    public UserResponseDTO createUser(@RequestBody CreateUserRequestDTO createUserRequest) {
        return userService.createUser(createUserRequest);
    }

    @PostMapping("/signin")
    public UserResponseDTO signIn(@RequestBody LoginRequestDTO loginRequest) {
        return userService.signIn(loginRequest);
    }

    @GetMapping("/{userId}")
    public UserResponseDTO getUser(@PathVariable String userId) {
        return userService.getUser(userId);
    }

    @GetMapping
    public List<UserResponseDTO> getAllUsers() {
        return userService.getAllUsers();
    }
}
