package com.example.blog_management.admin;

import com.example.blog_management.dto.CommentResponseDto;
import com.example.blog_management.dto.PostResponseDto;
import com.example.blog_management.dto.UsersResponseDto;
import com.example.blog_management.post.PostService;
import com.example.blog_management.security.CustomUserDetails;
import com.example.blog_management.user.User;
import com.example.blog_management.user.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private PostService postService;
    private UserService userService;
    public AdminController(PostService postService,UserService userService){
        this.postService = postService;
        this.userService = userService;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id){
        postService.deletePostByAdmin(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users")
    public ResponseEntity<Iterable<UsersResponseDto>> getAllUsers(@AuthenticationPrincipal CustomUserDetails userDetails){
        User currentUser = userDetails.getUser();
        return ResponseEntity.ok(userService.getAllUserByAdmin(currentUser));
    }

    @GetMapping("/posts")
    public ResponseEntity<Iterable<PostResponseDto>> getAllPosts(){
        return ResponseEntity.ok(postService.getAllPosts());
    }
}
