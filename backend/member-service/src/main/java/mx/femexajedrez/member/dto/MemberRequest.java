package mx.femexajedrez.member.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
public class MemberRequest {
    private String fenamacId;
    private String fideId;

    @NotBlank
    private String names;

    @NotBlank
    private String paterno;

    private String materno;
    private String curp;
    private String address;
    private String city;
    private String state;
    private String federation;
    private String email;
    private String phone;
    private LocalDate birthday;
    private MultipartFile photo;
    private Long clubId;
    private Long associationId;
    private String arbitroTitle;
    private String jugadorTitle;
}
