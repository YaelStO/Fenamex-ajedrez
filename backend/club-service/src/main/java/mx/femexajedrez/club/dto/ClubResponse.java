package mx.femexajedrez.club.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@Builder
public class ClubResponse {
    private Long id;
    private String name;
    private String location;
    private String email;
    private String state;
    private Long associationId;
    private String associationName;
    private String phone;
    private LocalDateTime createdAt;
}
