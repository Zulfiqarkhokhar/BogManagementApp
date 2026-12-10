package com.example.blog_management.post;

import com.example.blog_management.dto.CreatePostRequestDto;
import com.example.blog_management.dto.PostResponseDto;
import com.example.blog_management.dto.UpdatePostRequestDto;
import com.example.blog_management.security.CustomUserDetails;
import com.example.blog_management.user.User;
import jakarta.validation.Valid;
import lombok.Getter;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private PostService postService;

    public PostController(PostService postService){
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<PostResponseDto> createPost(@Valid @RequestBody CreatePostRequestDto createPostRequestDto,
                                                      @AuthenticationPrincipal CustomUserDetails userDetails){
        User currentUser = userDetails.getUser();
        return ResponseEntity.status(201).body(postService.save(createPostRequestDto,currentUser));
    }
    @GetMapping("/{id}")
    public ResponseEntity<PostResponseDto> getPostById(@PathVariable Long id){
        return ResponseEntity.ok(postService.getPostById(id));
    }
    @GetMapping
    public ResponseEntity<Iterable<PostResponseDto>> getAllPosts(){
        return ResponseEntity.ok(postService.getAllPosts());
    }
    @PutMapping("/{id}")
    public ResponseEntity<PostResponseDto> updatePost(@PathVariable Long id,
                                                      @Valid @RequestBody UpdatePostRequestDto updatePostRequestDto,
                                                      @AuthenticationPrincipal CustomUserDetails userDetails){
        User currentUser = userDetails.getUser();
        return ResponseEntity.ok(postService.updatePost(id,updatePostRequestDto,currentUser));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails){
        User currentUser = userDetails.getUser();
        postService.deletePost(id,currentUser);
        return ResponseEntity.noContent().build();
    }
}
