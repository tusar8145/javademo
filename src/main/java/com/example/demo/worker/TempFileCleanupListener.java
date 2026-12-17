package com.example.demo.worker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;

// Import job sesh hole upload kora temp file muche fele.
// FAILED hole file rakhe, jate restart korle abar pora jay.
// User import ar EMI import duijon-i eta use kore.
public class TempFileCleanupListener implements JobExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(TempFileCleanupListener.class);

    @Override
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() != BatchStatus.COMPLETED) {
            return;
        }
        String filePath = jobExecution.getJobParameters().getString("filePath");
        try {
            Files.deleteIfExists(Path.of(filePath));
        } catch (IOException e) {
            log.warn("Could not delete temp file {}", filePath, e);
        }
    }
}
