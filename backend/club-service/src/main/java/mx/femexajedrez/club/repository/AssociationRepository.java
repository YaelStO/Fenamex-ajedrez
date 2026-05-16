package mx.femexajedrez.club.repository;

import mx.femexajedrez.club.entity.Association;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssociationRepository extends JpaRepository<Association, Long> {
    List<Association> findByState(String state);
}
