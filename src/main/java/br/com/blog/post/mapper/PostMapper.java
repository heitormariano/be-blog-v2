package br.com.blog.post.mapper;

import br.com.blog.post.dto.PostRequest;
import br.com.blog.post.dto.PostResponse;
import br.com.blog.post.entity.Post;
import br.com.blog.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class PostMapper {

    public Post toEntity(PostRequest request, User author) {
        return Post.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .author(author)
                .build();
    }

    public PostResponse toResponse(Post post) {
        return PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .content(post.getContent())
                .authorUsername(post.getAuthor().getUsername())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
}

