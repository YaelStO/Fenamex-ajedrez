package mx.femexajedrez.rating.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class CombinedRatingResponse {
    private String idNo;
    private String fideNo;
    private String name;
    private String sex;
    private String fed;

    private RatingResponse standard;
    private RatingResponse rapid;
    private RatingResponse blitz;
}
