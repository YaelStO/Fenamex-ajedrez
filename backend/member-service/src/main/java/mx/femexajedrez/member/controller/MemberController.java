package mx.femexajedrez.member.controller;

import mx.femexajedrez.member.dto.MemberRequest;
import mx.femexajedrez.member.dto.MemberResponse;
import mx.femexajedrez.member.service.MemberService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MemberResponse> createMember(@ModelAttribute MemberRequest request,
                                                        @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(memberService.createMember(request, userId));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MemberResponse> updateMember(@PathVariable("id") Long id,
                                                        @ModelAttribute MemberRequest request) {
        return ResponseEntity.ok(memberService.updateMember(id, request));
    }

    @PostMapping("/{id}/validate")
    public ResponseEntity<MemberResponse> validateMember(@PathVariable("id") Long id,
                                                          @RequestHeader("X-User-Id") Long adminId) {
        return ResponseEntity.ok(memberService.validateMember(id, adminId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMember(@PathVariable("id") Long id) {
        memberService.deleteMember(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MemberResponse> getMember(@PathVariable("id") Long id) {
        return ResponseEntity.ok(memberService.getMember(id));
    }

    @GetMapping
    public ResponseEntity<List<MemberResponse>> getAllMembers() {
        return ResponseEntity.ok(memberService.getAllMembers());
    }

    @GetMapping("/search")
    public ResponseEntity<List<MemberResponse>> searchMembers(@RequestParam("q") String q) {
        return ResponseEntity.ok(memberService.searchMembers(q));
    }

    @GetMapping("/club/{clubId}")
    public ResponseEntity<List<MemberResponse>> getMembersByClub(@PathVariable("clubId") Long clubId) {
        return ResponseEntity.ok(memberService.getMembersByClub(clubId));
    }

    @GetMapping("/association/{associationId}")
    public ResponseEntity<List<MemberResponse>> getMembersByAssociation(@PathVariable("associationId") Long associationId) {
        return ResponseEntity.ok(memberService.getMembersByAssociation(associationId));
    }

    @GetMapping("/pending-validation")
    public ResponseEntity<List<MemberResponse>> getPendingValidation() {
        return ResponseEntity.ok(memberService.getPendingValidation());
    }

    @GetMapping("/{id}/credential")
    public ResponseEntity<byte[]> getCredentialPdf(@PathVariable("id") Long id) {
        byte[] pdf = memberService.generateCredentialPdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
            .filename("credential_" + id + ".pdf").build());
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @GetMapping("/files/{memberId}")
    public ResponseEntity<Resource> getPhoto(@PathVariable("memberId") Long memberId) {
        MemberResponse member = memberService.getMember(memberId);
        if (member.getPhotoUrl() == null) {
            return ResponseEntity.notFound().build();
        }
        String photoPath = memberService.getMember(memberId).getPhotoUrl()
            .replace("/api/members/files/", "").toString();
        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_JPEG)
            .body(new FileSystemResource(photoPath));
    }
}
