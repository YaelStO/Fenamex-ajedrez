package mx.femexajedrez.member.service;

import mx.femexajedrez.member.dto.MemberRequest;
import mx.femexajedrez.member.dto.MemberResponse;
import mx.femexajedrez.member.entity.Member;
import mx.femexajedrez.member.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final Path uploadDir;

    public MemberService(MemberRepository memberRepository,
                         @Value("${app.upload-dir}") String uploadDirPath) {
        this.memberRepository = memberRepository;
        this.uploadDir = Paths.get(uploadDirPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    public MemberResponse createMember(MemberRequest request, Long userId) {
        if (request.getFenamacId() != null && memberRepository.findByFenamacId(request.getFenamacId()).isPresent()) {
            throw new RuntimeException("FENAMAC ID already exists");
        }

        Member member = Member.builder()
            .fenamacId(request.getFenamacId())
            .fideId(request.getFideId())
            .names(request.getNames())
            .paterno(request.getPaterno())
            .materno(request.getMaterno())
            .curp(request.getCurp())
            .address(request.getAddress())
            .city(request.getCity())
            .state(request.getState())
            .federation(request.getFederation() != null ? request.getFederation() : "MEX")
            .email(request.getEmail())
            .phone(request.getPhone())
            .birthday(request.getBirthday())
            .clubId(request.getClubId())
            .associationId(request.getAssociationId())
            .arbitroTitle(request.getArbitroTitle())
            .jugadorTitle(request.getJugadorTitle())
            .validated(false)
            .build();

        if (request.getPhoto() != null && !request.getPhoto().isEmpty()) {
            String photoPath = saveFile(request.getPhoto());
            member.setPhotoPath(photoPath);
        }

        member = memberRepository.save(member);
        return mapToResponse(member);
    }

    public MemberResponse updateMember(Long id, MemberRequest request) {
        Member member = memberRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Member not found"));

        member.setFenamacId(request.getFenamacId());
        member.setFideId(request.getFideId());
        member.setNames(request.getNames());
        member.setPaterno(request.getPaterno());
        member.setMaterno(request.getMaterno());
        member.setCurp(request.getCurp());
        member.setAddress(request.getAddress());
        member.setCity(request.getCity());
        member.setState(request.getState());
        if (request.getFederation() != null) member.setFederation(request.getFederation());
        member.setEmail(request.getEmail());
        member.setPhone(request.getPhone());
        member.setBirthday(request.getBirthday());
        member.setArbitroTitle(request.getArbitroTitle());
        member.setJugadorTitle(request.getJugadorTitle());

        if (request.getPhoto() != null && !request.getPhoto().isEmpty()) {
            if (member.getPhotoPath() != null) {
                deleteFile(member.getPhotoPath());
            }
            member.setPhotoPath(saveFile(request.getPhoto()));
        }

        member = memberRepository.save(member);
        return mapToResponse(member);
    }

    public MemberResponse validateMember(Long id, Long adminId) {
        Member member = memberRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Member not found"));
        member.setValidated(true);
        member.setValidatedBy(adminId);
        member.setValidatedAt(LocalDateTime.now());
        member = memberRepository.save(member);
        return mapToResponse(member);
    }

    public void deleteMember(Long id) {
        Member member = memberRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Member not found"));
        if (member.getPhotoPath() != null) {
            deleteFile(member.getPhotoPath());
        }
        memberRepository.delete(member);
    }

    public MemberResponse getMember(Long id) {
        Member member = memberRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Member not found"));
        return mapToResponse(member);
    }

    public List<MemberResponse> getAllMembers() {
        return memberRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public List<MemberResponse> searchMembers(String query) {
        return memberRepository.search(query).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public List<MemberResponse> getMembersByClub(Long clubId) {
        return memberRepository.findByClubId(clubId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public List<MemberResponse> getMembersByAssociation(Long associationId) {
        return memberRepository.findByAssociationId(associationId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public List<MemberResponse> getPendingValidation() {
        return memberRepository.findByValidated(false).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public byte[] generateCredentialPdf(Long memberId) {
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new RuntimeException("Member not found"));

        try {
            com.itextpdf.kernel.pdf.PdfDocument pdfDoc = new com.itextpdf.kernel.pdf.PdfDocument(
                new com.itextpdf.kernel.pdf.PdfWriter(new java.io.ByteArrayOutputStream()));
            com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdfDoc);

            document.add(new com.itextpdf.layout.element.Paragraph("FEDERACIÓN DE AJEDREZ DE MÉXICO")
                .setFontSize(18).setBold().setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER));
            document.add(new com.itextpdf.layout.element.Paragraph("CREDENCIAL DE AFILIADO")
                .setFontSize(14).setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER));

            document.add(new com.itextpdf.layout.element.Paragraph("\n"));

            if (member.getPhotoPath() != null) {
                java.io.File photoFile = new java.io.File(member.getPhotoPath());
                if (photoFile.exists()) {
                    com.itextpdf.layout.element.Image img = new com.itextpdf.layout.element.Image(
                        com.itextpdf.io.image.ImageDataFactory.create(photoFile.getAbsolutePath()));
                    img.setWidth(100).setHeight(100);
                    document.add(img);
                }
            }

            document.add(new com.itextpdf.layout.element.Paragraph("ID FENAMAC: " + (member.getFenamacId() != null ? member.getFenamacId() : "N/A")));
            document.add(new com.itextpdf.layout.element.Paragraph("ID FIDE: " + (member.getFideId() != null ? member.getFideId() : "N/A")));
            document.add(new com.itextpdf.layout.element.Paragraph("Nombre: " + member.getNames() + " " + member.getPaterno() + " " + (member.getMaterno() != null ? member.getMaterno() : "")));
            document.add(new com.itextpdf.layout.element.Paragraph("Club: " + (member.getClubId() != null ? member.getClubId().toString() : "N/A")));
            document.add(new com.itextpdf.layout.element.Paragraph("Estado: " + (member.getState() != null ? member.getState() : "N/A")));
            document.add(new com.itextpdf.layout.element.Paragraph("Título Árbitro: " + (member.getArbitroTitle() != null ? member.getArbitroTitle() : "N/A")));
            document.add(new com.itextpdf.layout.element.Paragraph("Título Jugador: " + (member.getJugadorTitle() != null ? member.getJugadorTitle() : "N/A")));

            String qrData = "FENAMAC ID: " + (member.getFenamacId() != null ? member.getFenamacId() : "") +
                " | Name: " + member.getNames() + " " + member.getPaterno();
            try {
                com.google.zxing.Writer writer = new com.google.zxing.qrcode.QRCodeWriter();
                com.google.zxing.common.BitMatrix matrix = writer.encode(qrData,
                    com.google.zxing.BarcodeFormat.QR_CODE, 150, 150);
                java.awt.image.BufferedImage qrImage = new java.awt.image.BufferedImage(150, 150, java.awt.image.BufferedImage.TYPE_INT_RGB);
                for (int x = 0; x < 150; x++) {
                    for (int y = 0; y < 150; y++) {
                        qrImage.setRGB(x, y, matrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                    }
                }
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                javax.imageio.ImageIO.write(qrImage, "PNG", baos);
                com.itextpdf.layout.element.Image qrImg = new com.itextpdf.layout.element.Image(
                    com.itextpdf.io.image.ImageDataFactory.create(baos.toByteArray()));
                qrImg.setWidth(100).setHeight(100);
                document.add(qrImg);
            } catch (Exception e) {
                document.add(new com.itextpdf.layout.element.Paragraph("QR: " + qrData));
            }

            document.close();
            return ((java.io.ByteArrayOutputStream) pdfDoc.getWriter().getOutputStream()).toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating credential PDF", e);
        }
    }

    private String saveFile(MultipartFile file) {
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = originalFileName.contains(".") ?
            originalFileName.substring(originalFileName.lastIndexOf(".")) : "";
        String fileName = UUID.randomUUID() + extension;
        try {
            Path targetPath = uploadDir.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return targetPath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Could not save file", e);
        }
    }

    private void deleteFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException e) {
            // log error
        }
    }

    private MemberResponse mapToResponse(Member member) {
        return MemberResponse.builder()
            .id(member.getId())
            .fenamacId(member.getFenamacId())
            .fideId(member.getFideId())
            .names(member.getNames())
            .paterno(member.getPaterno())
            .materno(member.getMaterno())
            .curp(member.getCurp())
            .address(member.getAddress())
            .city(member.getCity())
            .state(member.getState())
            .federation(member.getFederation())
            .email(member.getEmail())
            .phone(member.getPhone())
            .birthday(member.getBirthday())
            .photoUrl(member.getPhotoPath() != null ? "/api/members/files/" + member.getId() : null)
            .clubName(member.getClubId() != null ? member.getClubId().toString() : null)
            .associationName(member.getAssociationId() != null ? member.getAssociationId().toString() : null)
            .arbitroTitle(member.getArbitroTitle())
            .jugadorTitle(member.getJugadorTitle())
            .validated(member.getValidated())
            .createdAt(member.getCreatedAt())
            .build();
    }
}
