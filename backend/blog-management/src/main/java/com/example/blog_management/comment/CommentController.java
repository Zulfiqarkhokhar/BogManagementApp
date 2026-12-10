package com.example.blog_management.comment;

import com.example.blog_management.dto.CommentResponseDto;
import com.example.blog_management.dto.CreateCommentRequestDto;
import com.example.blog_management.security.CustomUserDetails;
import com.example.blog_management.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CommentController {

    private CommentService commentService;

    public CommentController(CommentService commentService){
        this.commentService = commentService;
    }

    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<CommentResponseDto> addComment(@PathVariable Long postId, @RequestBody CreateCommentRequestDto createCommentRequestDto,
                                                         @AuthenticationPrincipal CustomUserDetails userDetails){
        User currentUser = userDetails.getUser();
        return ResponseEntity.status(201).body(commentService.addComment(postId,createCommentRequestDto,currentUser));
    }

    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<Iterable<CommentResponseDto>> getCommentsByPostId(@PathVariable Long postId){
        return ResponseEntity.ok(commentService.getCommentsByPostId(postId));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long commentId, @AuthenticationPrincipal CustomUserDetails userDetails){
        User currentUser = userDetails.getUser();
        commentService.deleteComment(commentId,currentUser);
        return ResponseEntity.noContent().build();
    }
}
