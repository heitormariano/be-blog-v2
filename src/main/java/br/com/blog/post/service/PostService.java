package br.com.blog.post.service;

import br.com.blog.exception.AccessDeniedException;
import br.com.blog.exception.ResourceNotFoundException;
import br.com.blog.post.dto.PostRequest;
import br.com.blog.post.dto.PostResponse;
import br.com.blog.post.entity.Post;
import br.com.blog.post.mapper.PostMapper;
import br.com.blog.post.repository.PostRepository;
import br.com.blog.user.entity.User;
import br.com.blog.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final UserService userService;
    private final PostMapper postMapper;

    public PostResponse create(PostRequest request) {
        User author = getCurrentUser();
        Post post = postMapper.toEntity(request, author);
        Post saved = postRepository.save(post);

        return postMapper.toResponse(saved);
    }

    public List<PostResponse> findPostsByAuthor() {
        User user = getCurrentUser();
        return postRepository.findByAuthor(user)
                .stream()
                .map(postMapper::toResponse)
                .toList();

    }

    public List<PostResponse> findAll() {
        return postRepository.findAll()
                .stream()
                .map(postMapper::toResponse)
                .toList();
    }

    public PostResponse update(Long id, PostRequest request) {
        Post post = getPostOwnedByAuthenticatedUser(id);

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setUpdatedAt(LocalDateTime.now());

        Post updated = postRepository.save(post);

        return postMapper.toResponse(updated);
    }

    public void delete(Long id) {
        Post post = getPostOwnedByAuthenticatedUser(id);
        postRepository.delete(post);
    }

    private Post getPostOwnedByAuthenticatedUser(Long id) {
        User user = getCurrentUser();
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post não encontrado")
                );

        if (!post.getAuthor().getId().equals(user.getId())) {
            throw new AccessDeniedException("Você não tem permissão para esta operação");
        }

        return post;
    }

    private User getCurrentUser() {
        return userService.getAuthenticatedUser();
    }

}

