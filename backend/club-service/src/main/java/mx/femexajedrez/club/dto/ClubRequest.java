package mx.femexajedrez.club.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ClubRequest {
    @NotBlank
    private String name;
    private String location;
    private String email;
    private String state;
    @NotNull
    private Long associationId;
    private String phone;
}
