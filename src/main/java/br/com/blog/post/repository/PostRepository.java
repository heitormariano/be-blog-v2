package br.com.blog.post.repository;

import br.com.blog.post.entity.Post;
import br.com.blog.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByAuthor(User author);
}
