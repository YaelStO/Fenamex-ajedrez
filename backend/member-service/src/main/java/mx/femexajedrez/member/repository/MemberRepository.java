package mx.femexajedrez.member.repository;

import mx.femexajedrez.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByFenamacId(String fenamacId);

    Optional<Member> findByFideId(String fideId);

    List<Member> findByClubId(Long clubId);

    List<Member> findByAssociationId(Long associationId);

    List<Member> findByValidated(Boolean validated);

    @Query("SELECT m FROM Member m WHERE " +
           "LOWER(m.names) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(m.paterno) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(m.materno) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "m.fenamacId LIKE CONCAT('%', :query, '%') OR " +
           "m.fideId LIKE CONCAT('%', :query, '%') OR " +
           "LOWER(m.curp) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Member> search(@Param("query") String query);
}
