package mx.femexajedrez.member.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
@Builder
public class MemberResponse {
    private Long id;
    private String fenamacId;
    private String fideId;
    private String names;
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
    private String photoUrl;
    private String clubName;
    private String associationName;
    private String arbitroTitle;
    private String jugadorTitle;
    private Boolean validated;
    private LocalDateTime createdAt;

    public <V, K> Map<K,V> getPhotoUrl() {
        return Map.of();
    }
}
