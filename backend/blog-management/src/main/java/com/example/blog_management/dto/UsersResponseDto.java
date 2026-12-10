package com.example.blog_management.dto;

import com.example.blog_management.user.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SecondaryRow;

@Getter
@SecondaryRow
@AllArgsConstructor
@NoArgsConstructor
public class UsersResponseDto {
    private Long id;
    private String name;
    private String email;
    private Role role;
}
