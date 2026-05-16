package mx.femexajedrez.post.controller;

import jakarta.validation.Valid;
import mx.femexajedrez.post.dto.PostRequest;
import mx.femexajedrez.post.dto.PostResponse;
import mx.femexajedrez.post.service.PostService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponse> createPost(@ModelAttribute @Valid PostRequest request,
                                                    @RequestHeader("X-User-Id") Long authorId) {
        return ResponseEntity.ok(postService.createPost(request, authorId));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponse> updatePost(@PathVariable("id") Long id,
                                                    @ModelAttribute @Valid PostRequest request) {
        return ResponseEntity.ok(postService.updatePost(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable("id") Long id) {
        postService.deletePost(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPost(@PathVariable("id") Long id) {
        return ResponseEntity.ok(postService.getPost(id));
    }

    @GetMapping
    public ResponseEntity<List<PostResponse>> getAllPosts() {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    @GetMapping("/public")
    public ResponseEntity<List<PostResponse>> getPublishedPosts() {
        return ResponseEntity.ok(postService.getPublishedPosts());
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<PostResponse>> getPostsByAuthor(@PathVariable("authorId") Long authorId) {
        return ResponseEntity.ok(postService.getPostsByAuthor(authorId));
    }

    @GetMapping("/files/{fileId}")
    public ResponseEntity<Resource> getFile(@PathVariable("fileId") Long fileId) {
        java.nio.file.Path filePath = postService.getFilePath(fileId);
        Resource resource = new FileSystemResource(filePath.toFile());
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        String contentType = "application/octet-stream";
        try {
            contentType = java.nio.file.Files.probeContentType(filePath);
        } catch (Exception ignored) {}
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(contentType))
            .body(resource);
    }
}
