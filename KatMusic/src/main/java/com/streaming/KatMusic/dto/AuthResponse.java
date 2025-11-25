package com.streaming.KatMusic.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String refreshToken;

    @lombok.Builder.Default
    private String type = "Bearer";

    private Long expiresIn;
    private UserDTO user;
}
