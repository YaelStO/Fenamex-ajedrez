package mx.femexajedrez.club.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@Builder
public class AssociationResponse {
    private Long id;
    private String name;
    private String state;
    private String email;
    private String phone;
    private String address;
    private LocalDateTime createdAt;
}
