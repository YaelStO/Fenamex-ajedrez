package mx.femexajedrez.rating.service;

import mx.femexajedrez.rating.dto.CombinedRatingResponse;
import mx.femexajedrez.rating.dto.RatingResponse;
import mx.femexajedrez.rating.entity.Rating;
import mx.femexajedrez.rating.repository.RatingRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;

    public RatingService(RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    public String uploadRatings(MultipartFile file, String type) {
        String normalizedType = type != null ? type.toUpperCase(Locale.ROOT) : "";
        if (!List.of("STANDARD", "RAPID", "BLITZ").contains(normalizedType)) {
            throw new IllegalArgumentException("Tipo de rating invalido. Usa STANDARD, RAPID o BLITZ");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo XLSX esta vacio");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".xlsx")) {
            throw new IllegalArgumentException("El archivo debe tener extension .xlsx");
        }

        String batchId = UUID.randomUUID().toString();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
                throw new IllegalArgumentException("El XLSX no contiene filas");
            }
            List<Rating> ratings = new ArrayList<>();
            DataFormatter formatter = new DataFormatter();
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

            Row headerRow = null;
            Map<String, Integer> colMap = Map.of();
            int headerRowNumber = -1;
            int rowsToScan = Math.min(sheet.getLastRowNum(), 10);
            for (int rowIndex = 0; rowIndex <= rowsToScan; rowIndex++) {
                Row possibleHeader = sheet.getRow(rowIndex);
                if (possibleHeader == null) continue;
                Map<String, Integer> possibleColMap = buildColumnMap(possibleHeader, formatter, evaluator);
                if (findColumn(possibleColMap, "name", "nombre", "nombres", "player", "jugador") != null) {
                    headerRow = possibleHeader;
                    colMap = possibleColMap;
                    headerRowNumber = rowIndex;
                    break;
                }
            }
            if (headerRow == null) {
                throw new IllegalArgumentException("El XLSX debe incluir encabezados con una columna de nombre (Name, Nombre, Nombres o Player)");
            }

            for (int i = headerRowNumber + 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isBlankRow(row, formatter, evaluator)) continue;

                String name = getCellStringValue(row, colMap, formatter, evaluator, "name", "nombre", "nombres", "player", "jugador");
                if (name == null || name.isBlank()) {
                    continue;
                }

                Rating rating = Rating.builder()
                    .type(normalizedType)
                    .idNo(getCellStringValue(row, colMap, formatter, evaluator, "id_no", "idno", "id", "fenamacid", "idfenamac"))
                    .fideNo(getCellStringValue(row, colMap, formatter, evaluator, "fide_no", "fideno", "fide", "fideid", "idfide"))
                    .name(name)
                    .sex(getCellStringValue(row, colMap, formatter, evaluator, "sex", "sexo", "genero"))
                    .fed(getCellStringValue(row, colMap, formatter, evaluator, "fed", "federation", "federacion"))
                    .clubName(getCellStringValue(row, colMap, formatter, evaluator, "clubname", "club_name", "club"))
                    .birthday(getCellDateValue(row, colMap, formatter, evaluator, "birthday", "birth", "nacimiento", "fechanacimiento"))
                    .rtgNat(getCellIntValue(row, colMap, formatter, evaluator, "rtg_nat", "rtgnat", "ratingnacional", "national", "nacional"))
                    .rtgInt(getCellIntValue(row, colMap, formatter, evaluator, "rtg_int", "rtgint", "ratinginternacional", "international", "internacional"))
                    .title(getCellStringValue(row, colMap, formatter, evaluator, "title", "titulo"))
                    .k(getCellStringValue(row, colMap, formatter, evaluator, "k"))
                    .gamesNat(getCellIntValue(row, colMap, formatter, evaluator, "games", "games_nat", "gamesnat", "partidas"))
                    .uploadBatch(batchId)
                    .build();

                ratings.add(rating);
            }

            if (ratings.isEmpty()) {
                throw new IllegalArgumentException("No se encontraron filas validas para importar");
            }

            ratingRepository.saveAll(ratings);
            return batchId;
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo leer el archivo XLSX", e);
        }
    }

    public List<RatingResponse> getRatingsByType(String type) {
        return ratingRepository.findByType(type.toUpperCase()).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public List<CombinedRatingResponse> searchCombined(String query) {
        List<Rating> allMatches = ratingRepository.search(query);

        Map<String, List<Rating>> grouped = allMatches.stream()
            .collect(Collectors.groupingBy(
                r -> r.getIdNo() != null ? r.getIdNo() : r.getName(),
                Collectors.toList()
            ));

        return grouped.values().stream()
            .map(this::combineRatings)
            .collect(Collectors.toList());
    }

    public List<RatingResponse> searchByType(String query, String type) {
        return ratingRepository.searchByType(query, type.toUpperCase()).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public byte[] downloadRatingsXlsx(String type) {
        List<Rating> ratings = type != null ?
            ratingRepository.findByType(type.toUpperCase()) :
            ratingRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Ratings");
            String[] headers = {"ID_No", "FIDE_No", "Name", "Sex", "Fed", "ClubName",
                "Birthday", "Rtg_Nat", "Rtg_Int", "Title", "K", "Games"};

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            int rowNum = 1;
            for (Rating r : ratings) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(r.getIdNo() != null ? r.getIdNo() : "");
                row.createCell(1).setCellValue(r.getFideNo() != null ? r.getFideNo() : "");
                row.createCell(2).setCellValue(r.getName() != null ? r.getName() : "");
                row.createCell(3).setCellValue(r.getSex() != null ? r.getSex() : "");
                row.createCell(4).setCellValue(r.getFed() != null ? r.getFed() : "");
                row.createCell(5).setCellValue(r.getClubName() != null ? r.getClubName() : "");
                row.createCell(6).setCellValue(r.getBirthday() != null ? r.getBirthday().toString() : "");
                row.createCell(7).setCellValue(r.getRtgNat() != null ? r.getRtgNat() : 0);
                row.createCell(8).setCellValue(r.getRtgInt() != null ? r.getRtgInt() : 0);
                row.createCell(9).setCellValue(r.getTitle() != null ? r.getTitle() : "");
                row.createCell(10).setCellValue(r.getK() != null ? r.getK() : "");
                row.createCell(11).setCellValue(r.getGamesNat() != null ? r.getGamesNat() : 0);
            }

            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            workbook.write(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Error generating XLSX", e);
        }
    }

    private CombinedRatingResponse combineRatings(List<Rating> ratings) {
        CombinedRatingResponse.CombinedRatingResponseBuilder builder = CombinedRatingResponse.builder();
        Rating first = ratings.get(0);

        builder.idNo(first.getIdNo())
            .fideNo(first.getFideNo())
            .name(first.getName())
            .sex(first.getSex())
            .fed(first.getFed());

        for (Rating r : ratings) {
            RatingResponse resp = mapToResponse(r);
            switch (r.getType()) {
                case "STANDARD" -> builder.standard(resp);
                case "RAPID" -> builder.rapid(resp);
                case "BLITZ" -> builder.blitz(resp);
            }
        }

        return builder.build();
    }

    private RatingResponse mapToResponse(Rating rating) {
        return RatingResponse.builder()
            .id(rating.getId())
            .type(rating.getType())
            .idNo(rating.getIdNo())
            .fideNo(rating.getFideNo())
            .name(rating.getName())
            .sex(rating.getSex())
            .fed(rating.getFed())
            .clubName(rating.getClubName())
            .birthday(rating.getBirthday())
            .rtgNat(rating.getRtgNat())
            .rtgInt(rating.getRtgInt())
            .title(rating.getTitle())
            .k(rating.getK())
            .gamesNat(rating.getGamesNat())
            .gamesInt(rating.getGamesInt())
            .build();
    }

    private String getCellStringValue(Row row, Map<String, Integer> colMap, DataFormatter formatter,
                                      FormulaEvaluator evaluator, String... keys) {
        Cell cell = getCell(row, colMap, keys);
        if (cell == null) return null;
        String value = formatter.formatCellValue(cell, evaluator).trim();
        return value.isEmpty() ? null : value;
    }

    private Integer getCellIntValue(Row row, Map<String, Integer> colMap, DataFormatter formatter,
                                    FormulaEvaluator evaluator, String... keys) {
        String value = getCellStringValue(row, colMap, formatter, evaluator, keys);
        if (value == null) return null;
        String numericValue = value.replace(",", "").trim();
        try {
            return (int) Math.round(Double.parseDouble(numericValue));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate getCellDateValue(Row row, Map<String, Integer> colMap, DataFormatter formatter,
                                       FormulaEvaluator evaluator, String... keys) {
        Cell cell = getCell(row, colMap, keys);
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        return parseDate(formatter.formatCellValue(cell, evaluator).trim());
    }

    private Cell getCell(Row row, Map<String, Integer> colMap, String... keys) {
        for (String key : keys) {
            Integer colIdx = colMap.get(normalizeHeader(key));
            if (colIdx != null) {
                return row.getCell(colIdx);
            }
        }
        return null;
    }

    private Integer findColumn(Map<String, Integer> colMap, String... keys) {
        for (String key : keys) {
            Integer colIdx = colMap.get(normalizeHeader(key));
            if (colIdx != null) return colIdx;
        }
        return null;
    }

    private Map<String, Integer> buildColumnMap(Row headerRow, DataFormatter formatter, FormulaEvaluator evaluator) {
        Map<String, Integer> colMap = new HashMap<>();
        for (Cell cell : headerRow) {
            String header = normalizeHeader(formatter.formatCellValue(cell, evaluator));
            if (!header.isBlank()) {
                colMap.put(header, cell.getColumnIndex());
            }
        }
        return colMap;
    }

    private boolean isBlankRow(Row row, DataFormatter formatter, FormulaEvaluator evaluator) {
        for (Cell cell : row) {
            if (!formatter.formatCellValue(cell, evaluator).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private String normalizeHeader(String value) {
        if (value == null) return "";
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");
        return normalized.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        String[] formats = {"yyyy-MM-dd", "dd/MM/yyyy", "MM/dd/yyyy", "yyyy/MM/dd"};
        for (String fmt : formats) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(fmt));
            } catch (DateTimeParseException ignored) {}
        }
        return null;
    }
}
