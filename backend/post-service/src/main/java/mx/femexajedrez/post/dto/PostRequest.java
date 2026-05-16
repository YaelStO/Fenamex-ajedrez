package mx.femexajedrez.post.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class PostRequest {
    @NotBlank
    private String title;
    private String description;
    private boolean published;
    private List<MultipartFile> files;
}
