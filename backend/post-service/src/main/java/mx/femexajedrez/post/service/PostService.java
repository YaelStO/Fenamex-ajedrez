package mx.femexajedrez.post.service;

import mx.femexajedrez.post.dto.PostFileResponse;
import mx.femexajedrez.post.dto.PostRequest;
import mx.femexajedrez.post.dto.PostResponse;
import mx.femexajedrez.post.entity.Post;
import mx.femexajedrez.post.entity.PostFile;
import mx.femexajedrez.post.repository.PostRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final Path uploadDir;

    public PostService(PostRepository postRepository,
                       @Value("${app.upload-dir}") String uploadDirPath) {
        this.postRepository = postRepository;
        this.uploadDir = Paths.get(uploadDirPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    public PostResponse createPost(PostRequest request, Long authorId) {
        Post post = Post.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .authorId(authorId)
            .published(request.isPublished())
            .files(new ArrayList<>())
            .build();

        if (request.getFiles() != null) {
            for (MultipartFile file : request.getFiles()) {
                if (!file.isEmpty()) {
                    PostFile postFile = savePostFile(file, post);
                    post.getFiles().add(postFile);
                }
            }
        }

        post = postRepository.save(post);
        return mapToResponse(post);
    }

    public PostResponse updatePost(Long id, PostRequest request) {
        Post post = postRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Post not found"));

        post.setTitle(request.getTitle());
        post.setDescription(request.getDescription());
        post.setPublished(request.isPublished());

        if (request.getFiles() != null) {
            for (MultipartFile file : request.getFiles()) {
                if (!file.isEmpty()) {
                    PostFile postFile = savePostFile(file, post);
                    post.getFiles().add(postFile);
                }
            }
        }

        post = postRepository.save(post);
        return mapToResponse(post);
    }

    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Post not found"));
        for (PostFile file : post.getFiles()) {
            deleteFile(file.getFilePath());
        }
        postRepository.delete(post);
    }

    public PostResponse getPost(Long id) {
        Post post = postRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Post not found"));
        return mapToResponse(post);
    }

    public List<PostResponse> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public List<PostResponse> getPublishedPosts() {
        return postRepository.findByPublishedTrueOrderByCreatedAtDesc().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public List<PostResponse> getPostsByAuthor(Long authorId) {
        return postRepository.findByAuthorIdOrderByCreatedAtDesc(authorId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public Path getFilePath(Long fileId) {
        Post post = postRepository.findAll().stream()
            .filter(p -> p.getFiles().stream().anyMatch(f -> f.getId().equals(fileId)))
            .findFirst().orElse(null);
        if (post == null) throw new RuntimeException("File not found");
        PostFile file = post.getFiles().stream()
            .filter(f -> f.getId().equals(fileId))
            .findFirst().orElseThrow(() -> new RuntimeException("File not found"));
        return Paths.get(file.getFilePath());
    }

    private PostFile savePostFile(MultipartFile file, Post post) {
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = originalFileName.contains(".") ?
            originalFileName.substring(originalFileName.lastIndexOf(".")) : "";
        String fileName = UUID.randomUUID() + extension;

        try {
            Path targetPath = uploadDir.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            return PostFile.builder()
                .post(post)
                .fileName(originalFileName)
                .fileType(file.getContentType())
                .filePath(targetPath.toString())
                .fileSize(file.getSize())
                .build();
        } catch (IOException e) {
            throw new RuntimeException("Could not save file", e);
        }
    }

    private void deleteFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException ignored) {}
    }

    private PostResponse mapToResponse(Post post) {
        return PostResponse.builder()
            .id(post.getId())
            .title(post.getTitle())
            .description(post.getDescription())
            .authorId(post.getAuthorId())
            .published(post.isPublished())
            .createdAt(post.getCreatedAt())
            .updatedAt(post.getUpdatedAt())
            .files(post.getFiles().stream()
                .map(f -> PostFileResponse.builder()
                    .id(f.getId())
                    .fileName(f.getFileName())
                    .fileType(f.getFileType())
                    .fileUrl("/api/posts/files/" + f.getId())
                    .fileSize(f.getFileSize())
                    .build())
                .collect(Collectors.toList()))
            .build();
    }
}
