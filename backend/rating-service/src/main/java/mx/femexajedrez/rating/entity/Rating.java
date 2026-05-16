package mx.femexajedrez.rating.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ratings", indexes = {
    @Index(name = "idx_id_no", columnList = "id_no"),
    @Index(name = "idx_fide_no", columnList = "fide_no"),
    @Index(name = "idx_name", columnList = "name"),
    @Index(name = "idx_type", columnList = "type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String type;

    @Column(name = "id_no", length = 20)
    private String idNo;

    @Column(name = "fide_no", length = 20)
    private String fideNo;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 10)
    private String sex;

    @Column(length = 10)
    private String fed;

    @Column(name = "club_name", length = 200)
    private String clubName;

    private LocalDate birthday;

    @Column(name = "rtg_nat")
    private Integer rtgNat;

    @Column(name = "rtg_int")
    private Integer rtgInt;

    @Column(length = 20)
    private String title;

    @Column(length = 10)
    private String k;

    @Column(name = "games_nat")
    private Integer gamesNat;

    @Column(name = "games_int")
    private Integer gamesInt;

    @Column(name = "upload_batch", length = 100)
    private String uploadBatch;

    @Column(name = "uploaded_at")
    private LocalDateTime uploadedAt;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
    }
}
