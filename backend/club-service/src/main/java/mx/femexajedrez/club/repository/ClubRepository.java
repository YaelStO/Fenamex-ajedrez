package mx.femexajedrez.club.repository;

import mx.femexajedrez.club.entity.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClubRepository extends JpaRepository<Club, Long> {
    List<Club> findByAssociationId(Long associationId);
    List<Club> findByState(String state);
}
