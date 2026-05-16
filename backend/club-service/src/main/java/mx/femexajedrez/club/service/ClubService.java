package mx.femexajedrez.club.service;

import mx.femexajedrez.club.dto.*;
import mx.femexajedrez.club.entity.Association;
import mx.femexajedrez.club.entity.Club;
import mx.femexajedrez.club.repository.AssociationRepository;
import mx.femexajedrez.club.repository.ClubRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClubService {

    private final AssociationRepository associationRepository;
    private final ClubRepository clubRepository;

    public ClubService(AssociationRepository associationRepository, ClubRepository clubRepository) {
        this.associationRepository = associationRepository;
        this.clubRepository = clubRepository;
    }

    public AssociationResponse createAssociation(AssociationRequest request) {
        Association association = Association.builder()
            .name(request.getName())
            .state(request.getState())
            .email(request.getEmail())
            .phone(request.getPhone())
            .address(request.getAddress())
            .build();
        association = associationRepository.save(association);
        return mapToResponse(association);
    }

    public AssociationResponse getAssociation(Long id) {
        Association association = associationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Association not found"));
        return mapToResponse(association);
    }

    public List<AssociationResponse> getAllAssociations() {
        return associationRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public ClubResponse createClub(ClubRequest request) {
        Association association = associationRepository.findById(request.getAssociationId())
            .orElseThrow(() -> new RuntimeException("Association not found"));

        Club club = Club.builder()
            .name(request.getName())
            .location(request.getLocation())
            .email(request.getEmail())
            .state(request.getState())
            .associationId(request.getAssociationId())
            .phone(request.getPhone())
            .build();
        club = clubRepository.save(club);
        return mapToResponse(club, association.getName());
    }

    public ClubResponse getClub(Long id) {
        Club club = clubRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Club not found"));
        String associationName = associationRepository.findById(club.getAssociationId())
            .map(Association::getName).orElse("N/A");
        return mapToResponse(club, associationName);
    }

    public List<ClubResponse> getAllClubs() {
        return clubRepository.findAll().stream()
            .map(club -> {
                String assocName = associationRepository.findById(club.getAssociationId())
                    .map(Association::getName).orElse("N/A");
                return mapToResponse(club, assocName);
            })
            .collect(Collectors.toList());
    }

    public List<ClubResponse> getClubsByAssociation(Long associationId) {
        return clubRepository.findByAssociationId(associationId).stream()
            .map(club -> {
                String assocName = associationRepository.findById(club.getAssociationId())
                    .map(Association::getName).orElse("N/A");
                return mapToResponse(club, assocName);
            })
            .collect(Collectors.toList());
    }

    public void deleteClub(Long id) {
        clubRepository.deleteById(id);
    }

    private AssociationResponse mapToResponse(Association association) {
        return AssociationResponse.builder()
            .id(association.getId())
            .name(association.getName())
            .state(association.getState())
            .email(association.getEmail())
            .phone(association.getPhone())
            .address(association.getAddress())
            .createdAt(association.getCreatedAt())
            .build();
    }

    private ClubResponse mapToResponse(Club club, String associationName) {
        return ClubResponse.builder()
            .id(club.getId())
            .name(club.getName())
            .location(club.getLocation())
            .email(club.getEmail())
            .state(club.getState())
            .associationId(club.getAssociationId())
            .associationName(associationName)
            .phone(club.getPhone())
            .createdAt(club.getCreatedAt())
            .build();
    }
}
