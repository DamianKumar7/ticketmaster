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
public class UserResponseDTO {
    private String id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private UserRole role;
}
