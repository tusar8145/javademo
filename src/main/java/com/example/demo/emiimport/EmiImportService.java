package com.example.demo.emiimport;

import com.example.demo.common.ExcelValidator;
import com.example.demo.common.ImportJobResponse;
import com.example.demo.worker.emiimport.EmiImportJobConfig;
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
public class EmiImportService {

    private final ExcelValidator validator;
    private final JobOperator jobOperator;
    private final JobRepository jobRepository;
    private final Job emiImportJob;

    public EmiImportService(ExcelValidator validator, JobOperator jobOperator,
                            JobRepository jobRepository, @Qualifier("emiImportJob") Job emiImportJob) {
        this.validator = validator;
        this.jobOperator = jobOperator;
        this.jobRepository = jobRepository;
        this.emiImportJob = emiImportJob;
    }

    public ImportJobResponse startImport(MultipartFile file) throws Exception {
        // 1. File check: faka kina, .xlsx kina
        validator.validateFile(file);

        // 2. Request sesh hole uploaded file muche jay, tai disk e copy kori
        Path tempFile = Files.createTempFile("emi-import-", ".xlsx");
        file.transferTo(tempFile);

        try {
            // 3. Header check
            validator.validateHeader(tempFile, "user_id", "amount", "date");

            // 4. Worker ke kaj dei. Job background e chole, eta sathe sathe return kore.
            JobParameters params = new JobParametersBuilder()
                    .addString("filePath", tempFile.toString())
                    .addString("fileName", file.getOriginalFilename(), false)
                    .toJobParameters();

            JobExecution execution;
            synchronized (this) {
                ensureNoImportRunning();
                execution = jobOperator.start(emiImportJob, params);
            }
            return ImportJobResponse.from(execution);
        } catch (Exception e) {
            Files.deleteIfExists(tempFile); // job shuru hoyni, tai file rekhe labh nai
            throw e;
        }
    }

    public ImportJobResponse getStatus(long executionId) {
        return ImportJobResponse.from(findExecution(executionId));
    }

    // FAILED job ke restart kore: je chunk e theme chilo, sekhan theke shuru hoy
    public ImportJobResponse restart(long executionId) {
        JobExecution failed = findExecution(executionId);
        synchronized (this) {
            ensureNoImportRunning();
            try {
                return ImportJobResponse.from(jobOperator.restart(failed));
            } catch (Exception e) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
            }
        }
    }

    // Ek somoy ekta-i EMI import cholbe. Duita import ek sathe same loan gulo lock korle
    // ekjon arekjon er jonno wait korte pare (deadlock). synchronized: check ar start er majhe
    // onno request dhukte pare na.
    private void ensureNoImportRunning() {
        if (!jobRepository.findRunningJobExecutions(EmiImportJobConfig.JOB_NAME).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Another EMI import is already running. Try again when it finishes.");
        }
    }

    private JobExecution findExecution(long executionId) {
        JobExecution execution = jobRepository.getJobExecution(executionId);
        if (execution == null || !EmiImportJobConfig.JOB_NAME.equals(execution.getJobInstance().getJobName())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Import job not found");
        }
        return execution;
    }
}
