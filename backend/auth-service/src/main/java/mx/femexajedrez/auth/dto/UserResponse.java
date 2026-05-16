package mx.femexajedrez.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import mx.femexajedrez.auth.enums.Role;

@Data
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String role;
    private Long associationId;
    private Long clubId;
    private boolean enabled;
}
