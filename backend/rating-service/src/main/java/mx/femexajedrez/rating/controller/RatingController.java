package mx.femexajedrez.rating.controller;

import mx.femexajedrez.rating.dto.CombinedRatingResponse;
import mx.femexajedrez.rating.dto.RatingResponse;
import mx.femexajedrez.rating.service.RatingService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping("/upload/{type}")
    public ResponseEntity<String> uploadRatings(@RequestParam("file") MultipartFile file,
                                                 @PathVariable("type") String type) {
        String batchId = ratingService.uploadRatings(file, type);
        return ResponseEntity.ok("Uploaded successfully. Batch ID: " + batchId);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<RatingResponse>> getRatingsByType(@PathVariable("type") String type) {
        return ResponseEntity.ok(ratingService.getRatingsByType(type));
    }

    @GetMapping("/search")
    public ResponseEntity<List<CombinedRatingResponse>> searchCombined(@RequestParam("q") String q) {
        return ResponseEntity.ok(ratingService.searchCombined(q));
    }

    @GetMapping("/search/{type}")
    public ResponseEntity<List<RatingResponse>> searchByType(@RequestParam("q") String q,
                                                              @PathVariable("type") String type) {
        return ResponseEntity.ok(ratingService.searchByType(q, type));
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadRatings(@RequestParam(value = "type", required = false) String type) {
        byte[] xlsx = ratingService.downloadRatingsXlsx(type);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDisposition(ContentDisposition.attachment()
            .filename("ratings" + (type != null ? "_" + type.toLowerCase() : "") + ".xlsx").build());
        return new ResponseEntity<>(xlsx, headers, HttpStatus.OK);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
