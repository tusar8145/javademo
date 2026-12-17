package com.example.demo.userimport.dto;

import java.time.LocalDateTime;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.step.StepExecution;

public record ImportJobResponse(
        long executionId,
        String fileName,
        String status,
        long readCount,
        long writeCount,
        long skipCount,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String errorMessage) {

    public static ImportJobResponse from(JobExecution execution) {
        long read = 0;
        long write = 0;
        long skip = 0;
        for (StepExecution step : execution.getStepExecutions()) {
            read += step.getReadCount();
            write += step.getWriteCount();
            skip += step.getSkipCount();
        }

        String error = rootCause(execution.getExitStatus().getExitDescription());

        return new ImportJobResponse(
                execution.getId(),
                execution.getJobParameters().getString("fileName"),
                execution.getStatus().name(),
                read, write, skip,
                execution.getStartTime(),
                execution.getEndTime(),
                error);
    }

    // Error er puro stack trace na diye shesh "Caused by:" line ta dei, ota-i asol karon
    private static String rootCause(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        return description.lines()
                .filter(line -> line.startsWith("Caused by:"))
                .reduce((first, second) -> second)
                .orElse(description.lines().findFirst().orElse(null));
    }
}
