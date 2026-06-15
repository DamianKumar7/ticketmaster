package com.example.event_service.DTO;

import com.example.event_service.Entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateUserRequestDTO {
    private String fullName;
    private String email;
    private String phoneNumber;
    private String password;
    private UserRole role;
}
