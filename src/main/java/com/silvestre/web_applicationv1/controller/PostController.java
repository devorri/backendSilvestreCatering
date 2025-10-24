package com.silvestre.web_applicationv1.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.silvestre.web_applicationv1.entity.Comment;
import com.silvestre.web_applicationv1.entity.Post;
import com.silvestre.web_applicationv1.entity.Reply;
import com.silvestre.web_applicationv1.service.PostService;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "http://localhost:5173")
public class PostController {

    @Autowired
    private PostService postService;

    // EXISTING ENDPOINTS
    @GetMapping
    public List<Post> getAllPosts() {
        return postService.getAllPosts();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Post> createPost(
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestPart(value = "image", required = false) MultipartFile imageFile,
            Principal principal) {
        
        Post newPost = new Post();
        newPost.setTitle(title);
        newPost.setContent(content);

        Post savedPost = postService.createPost(newPost, imageFile, principal.getName());
        return new ResponseEntity<>(savedPost, HttpStatus.CREATED);
    }

    // 🆕 COMMENT ENDPOINTS
    @PostMapping("/{postId}/comments")
    public ResponseEntity<Comment> addComment(@PathVariable Long postId, 
                                            @RequestBody CommentDto commentDto,
                                            Principal principal) {
        try {
            Comment comment = postService.addComment(postId, commentDto.getText(), principal.getName());
            return new ResponseEntity<>(comment, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<List<Comment>> getComments(@PathVariable Long postId) {
        try {
            List<Comment> comments = postService.getComments(postId);
            return ResponseEntity.ok(comments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // 🆕 REPLY ENDPOINTS
    @PostMapping("/comments/{commentId}/replies")
    public ResponseEntity<Reply> addReply(@PathVariable Long commentId,
                                        @RequestBody ReplyDto replyDto,
                                        Principal principal) {
        try {
            Reply reply = postService.addReply(commentId, replyDto.getText(), principal.getName());
            return new ResponseEntity<>(reply, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<?> deleteComment(@PathVariable Long commentId, Principal principal) {
        try {
            postService.deleteComment(commentId, principal.getName());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        }
    }
}

// 🆕 DTO CLASSES
class CommentDto {
    private String text;
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
}

class ReplyDto {
    private String text;
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
}