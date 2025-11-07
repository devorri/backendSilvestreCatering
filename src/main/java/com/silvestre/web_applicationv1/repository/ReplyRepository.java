package com.silvestre.web_applicationv1.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.silvestre.web_applicationv1.entity.Comment;
import com.silvestre.web_applicationv1.entity.Reply;

public interface ReplyRepository extends JpaRepository<Reply, Long> {
    List<Reply> findByCommentOrderByIdAsc(Comment comment);
}