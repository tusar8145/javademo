package com.example.demo.userimport;

import com.example.demo.userimport.dto.ImportJobResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/users/import")
public class UserImportController {

    private final UserImportService importService;

    public UserImportController(UserImportService importService) {
        this.importService = importService;
    }

    // Excel upload + validation -> thik thakle worker e jay, sathe sathe executionId return kore
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportJobResponse> importUsers(@RequestParam("file") MultipartFile file) throws Exception {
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
