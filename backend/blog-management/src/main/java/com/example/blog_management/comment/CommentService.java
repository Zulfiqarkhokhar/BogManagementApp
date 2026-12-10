package com.example.blog_management.comment;

import com.example.blog_management.dto.CommentResponseDto;
import com.example.blog_management.dto.CreateCommentRequestDto;
import com.example.blog_management.exception.AccessDeniedException;
import com.example.blog_management.exception.ResourceNotFoundException;
import com.example.blog_management.exception.UserNotFoundException;
import com.example.blog_management.post.Post;
import com.example.blog_management.post.PostRepository;
import com.example.blog_management.user.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private CommentRepository commentRepository;
    private PostRepository postRepository;
    public CommentService(CommentRepository commentRepository,PostRepository postRepository){
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
    }

    public CommentResponseDto addComment(Long postId, CreateCommentRequestDto createCommentRequestDto, User user){

        if(user == null){
            throw new UserNotFoundException("User not found");
        }
        Post post = postRepository.findById(postId).orElseThrow(()->new ResourceNotFoundException("Post not found"));

        Comment comment = new Comment();
        comment.setContent(createCommentRequestDto.getContent());
        comment.setUser(user);
        comment.setPost(post);

        Comment savedComment = commentRepository.save(comment);

        return new CommentResponseDto(
                savedComment.getId(),
                savedComment.getContent(),
                savedComment.getUser().getName(),
                savedComment.getUser().getEmail(),
                savedComment.getCreatedAt(),
                savedComment.getPost().getId()
        );
    }

    public List<CommentResponseDto> getCommentsByPostId(Long postId){

        Post post = postRepository.findById(postId).orElseThrow(()->new ResourceNotFoundException("Post not found"));
        return post.getComments().stream().map(comment -> new CommentResponseDto(
                comment.getId(),
                comment.getContent(),
                comment.getUser().getName(),
                comment.getUser().getEmail(),
                comment.getCreatedAt(),
                comment.getPost().getId()
        )).toList();
    }

    public void deleteComment(Long commentId,User user){

        Comment commentToDelete = commentRepository.findById(commentId).orElseThrow(()->new ResourceNotFoundException("Comment not found"));
        if(user == null){
            throw new UserNotFoundException("User not found");
        }
        if(!user.getId().equals(commentToDelete.getUser().getId())){
            throw new AccessDeniedException("You are not authorized to delete this comment");
        }
        commentRepository.delete(commentToDelete);
    }


}
