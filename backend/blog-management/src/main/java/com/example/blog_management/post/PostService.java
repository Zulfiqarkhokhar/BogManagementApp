package com.example.blog_management.post;

import com.example.blog_management.dto.CreatePostRequestDto;
import com.example.blog_management.dto.PostResponseDto;
import com.example.blog_management.dto.UpdatePostRequestDto;
import com.example.blog_management.exception.AccessDeniedException;
import com.example.blog_management.exception.ResourceNotFoundException;
import com.example.blog_management.exception.UserNotFoundException;
import com.example.blog_management.user.User;
import com.example.blog_management.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import java.util.ArrayList;
import java.util.List;

@Service
public class PostService {

    private PostRepository postRepository;
    private UserRepository userRepository;

    public PostService(PostRepository postRepository,UserRepository userRepository){
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    public PostResponseDto save(CreatePostRequestDto post, User user){
        if(user == null){
            throw new UserNotFoundException("User not found");
        }

        Post newPost = new Post();
        newPost.setTitle(post.getTitle());
        newPost.setContent(post.getContent());
        newPost.setUser(user);

        Post savedPost = postRepository.save(newPost);

        return new PostResponseDto(savedPost.getId(),
                savedPost.getTitle(),
                savedPost.getContent(),
                savedPost.getCreatedAt(),
                savedPost.getUpdatedAt(),
                savedPost.getUser().getName(),
                savedPost.getUser().getEmail());

    }

    public List<PostResponseDto> getAllPosts(){
        List<Post> posts = postRepository.findAll();
        List<PostResponseDto> postResponseDtos = new ArrayList<>();
        for(Post post:posts){
            postResponseDtos.add(new PostResponseDto(post.getId(),
                    post.getTitle(),
                    post.getContent(),
                    post.getCreatedAt(),
                    post.getUpdatedAt(),
                    post.getUser().getName(),
                    post.getUser().getEmail()));
        }
        return postResponseDtos;
    }

    public PostResponseDto getPostById(Long id){
        Post post = postRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Post not found"));
        return new PostResponseDto(post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                post.getUser().getName(),
                post.getUser().getEmail());
    }

    public PostResponseDto updatePost(Long id, UpdatePostRequestDto post, User user){
        Post postToUpdate = postRepository.findById(id).orElseThrow(()->new ResourceAccessException("Post not found"));

        if(user == null){
            throw new UserNotFoundException("User not found");
        }
        if(!user.getId().equals(postToUpdate.getUser().getId())){
            throw new AccessDeniedException("You are not authorized to update this post");
        }
        postToUpdate.setTitle(post.getTitle());
        postToUpdate.setContent(post.getContent());
        Post updatedPost = postRepository.save(postToUpdate);

        return new PostResponseDto(
                updatedPost.getId(),
                updatedPost.getTitle(), updatedPost.getContent(),
                updatedPost.getCreatedAt(), updatedPost.getUpdatedAt(),
                updatedPost.getUser().getName(), updatedPost.getUser().getEmail()
        );
    }

    public void deletePost(Long id,User user){
        Post postToDelete = postRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Post not found"));
        if(user == null){
            throw new UserNotFoundException("User not found");
        }
        if(!user.getId().equals(postToDelete.getUser().getId())){
            throw new AccessDeniedException("You are not authorized to delete this post");
        }
        postRepository.delete(postToDelete);
    }

    @Transactional
    public void deletePostByAdmin(Long id){
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        postRepository.delete(post);
    }
}
