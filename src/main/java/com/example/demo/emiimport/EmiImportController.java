package com.example.demo.emiimport;

import com.example.demo.common.ImportJobResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/emi-payments/import")
public class EmiImportController {

    private final EmiImportService importService;

    public EmiImportController(EmiImportService importService) {
        this.importService = importService;
    }

    // Excel (user_id | amount | date) upload + validation -> worker e jay, sathe sathe executionId return kore
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportJobResponse> importEmis(@RequestParam("file") MultipartFile file) throws Exception {
        return ResponseEntity.accepted().body(importService.startImport(file));
    }

    // Progress/status check
    @GetMapping("/{executionId}")
    public ImportJobResponse getStatus(@PathVariable long executionId) {
        return importService.getStatus(executionId);
    }

    // FAILED import abar chalano
    @PostMapping("/{executionId}/restart")
    public ResponseEntity<ImportJobResponse> restart(@PathVariable long executionId) {
        return ResponseEntity.accepted().body(importService.restart(executionId));
    }
}
