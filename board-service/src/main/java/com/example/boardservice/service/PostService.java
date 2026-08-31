package com.example.boardservice.service;

import com.example.boardservice.client.UserClient;
import com.example.boardservice.domain.Post;
import com.example.boardservice.dto.PostResponseDto;
import com.example.boardservice.dto.PostRequestDto;
import com.example.boardservice.dto.UserDto;
import com.example.boardservice.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {
    private final RestTemplate restTemplate;
    private final PostRepository postRepository;
    private final UserClient userClient;
    private final UserClientWrapper userClientWrapper;

    @Value("${services.user.base-url}")
    private String userServiceBaseUrl;

    // 게시글 작성
    @Transactional
    public PostResponseDto createPost(PostRequestDto request) {
        // Post 생성
        Post post = Post.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .userId(request.getUserId())
                .build();

        Post savedPost = postRepository.save(post);
        UserDto user = userClientWrapper.getUser(savedPost.getUserId());
        return PostResponseDto.of(savedPost, user);
    }

    // 게시글 목록 조회
    public List<PostResponseDto> getAllPosts() {
        List<Post> posts =  postRepository.findAll();
        return posts.stream()
                .map(post -> PostResponseDto.of(post, userClientWrapper.getUser(post.getUserId())))
                .toList();
    }
    // 게시글 상세 조회
    public PostResponseDto getPost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));

        // 작성자 정보 가져오기
        UserDto user = userClientWrapper.getUser(post.getUserId());

        return PostResponseDto.of(post, user);
    }

    // 게시글 수정
    @Transactional
    public PostResponseDto updatePost(Long id, PostRequestDto request) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));

        post.update(request.getTitle(), request.getContent());

        UserDto user = userClientWrapper.getUser(post.getUserId());

        return PostResponseDto.of(post, user);
    }

    // 게시글 삭제
    @Transactional
    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));

        postRepository.delete(post);
    }
}
