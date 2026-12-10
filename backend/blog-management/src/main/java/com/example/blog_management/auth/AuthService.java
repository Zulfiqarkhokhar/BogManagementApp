package com.example.blog_management.auth;

import com.example.blog_management.dto.UserRegisterRequestDto;
import com.example.blog_management.dto.UserRegisterResponseDto;
import com.example.blog_management.exception.DuplicateResourceException;
import com.example.blog_management.user.Role;
import com.example.blog_management.user.User;
import com.example.blog_management.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserRegisterResponseDto register(UserRegisterRequestDto registerRequestDto) throws DuplicateResourceException {

        User userExists = userRepository.findByEmail(registerRequestDto.getEmail());
        if(userExists != null){
            throw new DuplicateResourceException("User Already Exist with email: "+registerRequestDto.getEmail());
        }

        User user = new User();
        user.setEmail(registerRequestDto.getEmail());
        String encodePassword = passwordEncoder.encode(registerRequestDto.getPassword());
        user.setPassword(encodePassword);
        user.setName(registerRequestDto.getName());
        user.setRole(Role.ROLE_USER);

        userRepository.save(user);

        UserRegisterResponseDto registerResponseDto = new UserRegisterResponseDto();
        registerResponseDto.setEmail(user.getEmail());
        registerResponseDto.setMessage("User Registered Successfully");

        return registerResponseDto;

    }
}
