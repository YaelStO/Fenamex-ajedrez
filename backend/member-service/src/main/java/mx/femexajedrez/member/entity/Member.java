package mx.femexajedrez.member.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "members")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fenamac_id", unique = true, length = 20)
    private String fenamacId;

    @Column(name = "fide_id", length = 20)
    private String fideId;

    @Column(nullable = false, length = 100)
    private String names;

    @Column(name = "paterno", nullable = false, length = 100)
    private String paterno;

    @Column(name = "materno", length = 100)
    private String materno;

    @Column(length = 18)
    private String curp;

    @Column(length = 255)
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(length = 50)
    @Builder.Default
    private String federation = "MEX";

    @Column(length = 100)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Column(name = "photo_path", length = 500)
    private String photoPath;

    @Column(name = "club_id")
    private Long clubId;

    @Column(name = "association_id")
    private Long associationId;

    @Column(name = "arbitro_title", length = 100)
    private String arbitroTitle;

    @Column(name = "jugador_title", length = 100)
    private String jugadorTitle;

    @Column(nullable = false)
    @Builder.Default
    private Boolean validated = false;

    @Column(name = "validated_by")
    private Long validatedBy;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
