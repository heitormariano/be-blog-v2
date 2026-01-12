package br.com.blog.post.dto;

import lombok.Data;

@Data
public class PostRequest {
    private String title;
    private String content;
}

