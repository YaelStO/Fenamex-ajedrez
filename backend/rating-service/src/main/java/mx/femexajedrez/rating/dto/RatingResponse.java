package mx.femexajedrez.rating.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@Builder
public class RatingResponse {
    private Long id;
    private String type;
    private String idNo;
    private String fideNo;
    private String name;
    private String sex;
    private String fed;
    private String clubName;
    private LocalDate birthday;
    private Integer rtgNat;
    private Integer rtgInt;
    private String title;
    private String k;
    private Integer gamesNat;
    private Integer gamesInt;
}
