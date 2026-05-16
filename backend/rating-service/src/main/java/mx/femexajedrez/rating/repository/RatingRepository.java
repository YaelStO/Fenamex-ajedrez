package mx.femexajedrez.rating.repository;

import mx.femexajedrez.rating.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findByType(String type);

    @Query("SELECT r FROM Rating r WHERE " +
           "LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "r.idNo LIKE CONCAT('%', :query, '%') OR " +
           "r.fideNo LIKE CONCAT('%', :query, '%')")
    List<Rating> search(@Param("query") String query);

    @Query("SELECT r FROM Rating r WHERE " +
           "LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) AND r.type = :type")
    List<Rating> searchByType(@Param("query") String query, @Param("type") String type);

    void deleteByUploadBatch(String uploadBatch);
}
