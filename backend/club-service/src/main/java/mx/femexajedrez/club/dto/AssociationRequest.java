package mx.femexajedrez.club.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AssociationRequest {
    @NotBlank
    private String name;
    private String state;
    private String email;
    private String phone;
    private String address;
}
