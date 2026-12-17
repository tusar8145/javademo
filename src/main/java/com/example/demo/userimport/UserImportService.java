package com.example.demo.userimport;

import com.example.demo.common.ExcelValidator;
import com.example.demo.common.ImportJobResponse;
import com.example.demo.worker.userimport.UserImportJobConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserImportService {

    private final ExcelValidator validator;
    private final JobOperator jobOperator;
    private final JobRepository jobRepository;
    private final Job userImportJob;

    // Ekhon duita Job ache (user import, EMI import), tai @Qualifier diye bole dei kon ta lagbe
    public UserImportService(ExcelValidator validator, JobOperator jobOperator,
                             JobRepository jobRepository, @Qualifier("userImportJob") Job userImportJob) {
        this.validator = validator;
        this.jobOperator = jobOperator;
        this.jobRepository = jobRepository;
        this.userImportJob = userImportJob;
    }

    public ImportJobResponse startImport(MultipartFile file) throws Exception {
        // 1. File check: faka kina, .xlsx kina
        validator.validateFile(file);

        // 2. Request sesh hole uploaded file muche jay, tai disk e copy kori
        Path tempFile = Files.createTempFile("user-import-", ".xlsx");
        file.transferTo(tempFile);

        // 3. Header check. Vul hole file muche 400 error dei.
        try {
            validator.validateHeader(tempFile, "name", "email");
        } catch (ResponseStatusException e) {
            Files.deleteIfExists(tempFile);
            throw e;
        }

        // 4. Worker ke kaj dei. Job background e chole, eta sathe sathe return kore.
        JobParameters params = new JobParametersBuilder()
                .addString("filePath", tempFile.toString())
                .addString("fileName", file.getOriginalFilename(), false)
                .toJobParameters();

        JobExecution execution = jobOperator.start(userImportJob, params);
        return ImportJobResponse.from(execution);
    }

    public ImportJobResponse getStatus(long executionId) {
        return ImportJobResponse.from(findExecution(executionId));
    }

    // FAILED job ke restart kore: je chunk e theme chilo, sekhan theke shuru hoy
    public ImportJobResponse restart(long executionId) {
        JobExecution failed = findExecution(executionId);
        try {
            JobExecution restarted = jobOperator.restart(failed);
            return ImportJobResponse.from(restarted);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    private JobExecution findExecution(long executionId) {
        JobExecution execution = jobRepository.getJobExecution(executionId);
        if (execution == null || !UserImportJobConfig.JOB_NAME.equals(execution.getJobInstance().getJobName())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Import job not found");
        }
        return execution;
    }
}
