package com.streaming.KatMusic.controller.api;

import com.streaming.KatMusic.dto.AuthResponse;
import com.streaming.KatMusic.dto.LoginRequest;
import com.streaming.KatMusic.dto.UserDTO;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.security.JwtService;
import com.streaming.KatMusic.service.CustomUserDetailsService;
import com.streaming.KatMusic.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final UserService userService;
    
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        User user = userService.getUserByEmail(request.getEmail());

        String jwtToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        UserDTO userDTO = UserDTO.builder()
                .userId(user.getUser_id())
                .username(user.getUsername())
                .email(user.getEmail())
                .plan(user.getPlan())
                .role(user.getRole().name())
                .build();

        AuthResponse response = AuthResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken)
                .type("Bearer")
                .expiresIn(jwtService.getExpirationTime())
                .user(userDTO)
                .build();

        return ResponseEntity.ok(response);
    }
    @GetMapping("/validate")
    public ResponseEntity<String> validateToken() {
        return ResponseEntity.ok("Token is valid");
    }
}
