package com.example.blog_management.auth;

import com.example.blog_management.dto.LoginRequestDto;
import com.example.blog_management.dto.LoginResponseDto;
import com.example.blog_management.dto.UserRegisterRequestDto;
import com.example.blog_management.dto.UserRegisterResponseDto;
import com.example.blog_management.exception.DuplicateResourceException;
import com.example.blog_management.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController

@RequestMapping("/api/auth")
public class AuthController {
    private AuthenticationManager authenticationManager;

    private JwtService jwtService;

    private AuthService authService;

    public AuthController(AuthenticationManager authenticationManager,JwtService jwtService,AuthService authService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponseDto login(
            @Valid @RequestBody LoginRequestDto loginRequestDto) {

        Authentication authenticationRequest =
                UsernamePasswordAuthenticationToken.unauthenticated(
                        loginRequestDto.getEmail(),
                        loginRequestDto.getPassword()
                );

        Authentication authentication =
                authenticationManager.authenticate(authenticationRequest);

        String token = jwtService.generateToken(authentication);

        return new LoginResponseDto(token);
    }
    @PostMapping("/register")
    public ResponseEntity<UserRegisterResponseDto> register(@Valid @RequestBody UserRegisterRequestDto registerRequestDto) throws DuplicateResourceException {
        UserRegisterResponseDto registerResponseDto = authService.register(registerRequestDto);

        return ResponseEntity.status(201).body(registerResponseDto);
    }
}
