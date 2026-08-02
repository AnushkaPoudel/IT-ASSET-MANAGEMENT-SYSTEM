package org.app.itassetmanagementsystem.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class LoginResponseDTO {

    private String token;

    private Long employeeId;

    private String employeeCode;

    private String employeeName;

    private String email;

    private String role;
}