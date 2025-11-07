package com.silvestre.web_applicationv1.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.silvestre.web_applicationv1.entity.Comment;
import com.silvestre.web_applicationv1.entity.Post;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPostOrderByIdAsc(Post post);
    long countByPost(Post post);
}