package mx.femexajedrez.club.controller;

import jakarta.validation.Valid;
import mx.femexajedrez.club.dto.*;
import mx.femexajedrez.club.service.ClubService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clubs")
public class ClubController {

    private final ClubService clubService;

    public ClubController(ClubService clubService) {
        this.clubService = clubService;
    }

    @PostMapping("/associations")
    public ResponseEntity<AssociationResponse> createAssociation(@Valid @RequestBody AssociationRequest request) {
        return ResponseEntity.ok(clubService.createAssociation(request));
    }

    @GetMapping("/associations")
    public ResponseEntity<List<AssociationResponse>> getAllAssociations() {
        return ResponseEntity.ok(clubService.getAllAssociations());
    }

    @GetMapping("/associations/{id}")
    public ResponseEntity<AssociationResponse> getAssociation(@PathVariable("id") Long id) {
        return ResponseEntity.ok(clubService.getAssociation(id));
    }

    @PostMapping
    public ResponseEntity<ClubResponse> createClub(@Valid @RequestBody ClubRequest request) {
        return ResponseEntity.ok(clubService.createClub(request));
    }

    @GetMapping
    public ResponseEntity<List<ClubResponse>> getAllClubs() {
        return ResponseEntity.ok(clubService.getAllClubs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClubResponse> getClub(@PathVariable("id") Long id) {
        return ResponseEntity.ok(clubService.getClub(id));
    }

    @GetMapping("/by-association/{associationId}")
    public ResponseEntity<List<ClubResponse>> getClubsByAssociation(@PathVariable("associationId") Long associationId) {
        return ResponseEntity.ok(clubService.getClubsByAssociation(associationId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClub(@PathVariable("id") Long id) {
        clubService.deleteClub(id);
        return ResponseEntity.noContent().build();
    }
}
