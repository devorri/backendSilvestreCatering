package com.silvestre.web_applicationv1.service;

import com.silvestre.web_applicationv1.entity.*;
import com.silvestre.web_applicationv1.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    private static final String PUBLIC_PATH_PREFIX = "/post_uploads/";
    private static final Path UPLOAD_PATH = Paths.get("post_uploads"); 

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ReplyRepository replyRepository;

    // 🆕 LIKE METHODS
    public void toggleLike(Long postId, String username) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
        
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
            
        if (post.getLikedBy().contains(user)) {
            post.getLikedBy().remove(user);
        } else {
            post.getLikedBy().add(user);
        }
        
        postRepository.save(post);
    }
    
    public int getLikeCount(Long postId) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
        return post.getLikedBy().size();
    }
    
    public boolean hasUserLiked(Long postId, String username) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
        User user = userRepository.findByEmail(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return post.getLikedBy().contains(user);
    }
    
    // 🆕 COMMENT METHODS
    public Comment addComment(Long postId, String text, String username) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
            
        Comment comment = new Comment();
        comment.setText(text);
        comment.setUsername(username);
        comment.setPost(post);
        
        return commentRepository.save(comment);
    }
    
    public List<Comment> getComments(Long postId) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
        return commentRepository.findByPostOrderByIdAsc(post);
    }
    
    // 🆕 REPLY METHODS
    public Reply addReply(Long commentId, String text, String username) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new RuntimeException("Comment not found"));
            
        Reply reply = new Reply();
        reply.setText(text);
        reply.setUsername(username);
        reply.setComment(comment);
        
        return replyRepository.save(reply);
    }
    
    public void deleteComment(Long commentId, String username) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new RuntimeException("Comment not found"));
            
        if (!comment.getUsername().equals(username)) {
            throw new RuntimeException("You can only delete your own comments");
        }
        
        commentRepository.delete(comment);
    }

    // YOUR EXISTING METHODS (UNCHANGED)
    public Post createPost(Post post, MultipartFile imageFile, String username) {
        try {
            System.out.println("🚀 Creating post for user: " + username);
            
            User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
            
            post.setAuthor(user);
            
            if (imageFile != null && !imageFile.isEmpty()) {
                System.out.println("📸 Processing image file: " + imageFile.getOriginalFilename());
                String imageUrl = saveImage(imageFile);
                post.setImageUrl(imageUrl); 
                System.out.println("✅ Image saved with URL: " + imageUrl);
            } else {
                System.out.println("ℹ️ No image file provided");
            }
            
            Post savedPost = postRepository.save(post);
            System.out.println("💾 Post saved successfully with ID: " + savedPost.getId());
            return savedPost;
            
        } catch (Exception e) {
            System.out.println("❌ Failed to create post (SERVER EXCEPTION): " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to create post: " + e.getMessage(), e);
        }
    }

    private String saveImage(MultipartFile imageFile) throws IOException {
        if (Files.notExists(UPLOAD_PATH)) {
            Files.createDirectories(UPLOAD_PATH);
            System.out.println("📁 Upload directory created at: " + UPLOAD_PATH.toAbsolutePath());
        } else {
            System.out.println("📁 Upload directory already exists at: " + UPLOAD_PATH.toAbsolutePath());
        }
        
        String originalFilename = org.springframework.util.StringUtils.cleanPath(imageFile.getOriginalFilename());
        String fileName = System.currentTimeMillis() + "_" + originalFilename;
        Path destinationFile = UPLOAD_PATH.resolve(fileName);
        Files.copy(imageFile.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
        
        System.out.println("✅ File saved successfully to: " + destinationFile.toAbsolutePath());
        return PUBLIC_PATH_PREFIX + fileName; 
    }

    public List<Post> getAllPosts() {
        List<Post> posts = postRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        System.out.println("📋 Retrieved " + posts.size() + " posts");
        return posts;
    }
    
    public Optional<Post> getPostById(Long id) {
        return postRepository.findById(id);
    }
    
    public Post updatePost(Long id, Post postDetails) {
        Post post = postRepository.findById(id)
             .orElseThrow(() -> new RuntimeException("Post not found with id: " + id));
        
        post.setTitle(postDetails.getTitle());
        post.setContent(postDetails.getContent());
        
        return postRepository.save(post);
    }
    
    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
             .orElseThrow(() -> new RuntimeException("Post not found with id: " + id));
        postRepository.delete(post);
    }
}