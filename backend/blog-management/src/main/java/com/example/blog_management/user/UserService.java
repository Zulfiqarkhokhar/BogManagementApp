package com.example.blog_management.user;

import com.example.blog_management.dto.UsersResponseDto;
import com.example.blog_management.exception.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public List<UsersResponseDto> getAllUserByAdmin(User currentUser){
        if(currentUser.getRole() != Role.ROLE_ADMIN){
            throw new AccessDeniedException("You are not authorized to access this resource");
        }
        List<User> users = userRepository.findAll();
        List<UsersResponseDto> usersResponseDtos = new ArrayList<>();
        for(User user:users){
            usersResponseDtos.add(new UsersResponseDto(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole()
            ));
        }

        return usersResponseDtos;
    }
}
