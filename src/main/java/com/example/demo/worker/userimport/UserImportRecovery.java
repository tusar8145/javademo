package com.example.demo.worker.userimport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// App crash/restart hole cholte thaka job DB te "STARTED" hoye atke thake.
// App abar start hole oigulo FAILED mark kori, jate restart API diye chalano jay.
@Component
public class UserImportRecovery {

    private static final Logger log = LoggerFactory.getLogger(UserImportRecovery.class);

    private final JobRepository jobRepository;
    private final JobOperator jobOperator;

    public UserImportRecovery(JobRepository jobRepository, JobOperator jobOperator) {
        this.jobRepository = jobRepository;
        this.jobOperator = jobOperator;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void markCrashedImportsAsFailed() {
        for (JobExecution execution : jobRepository.findRunningJobExecutions(UserImportJobConfig.JOB_NAME)) {
            log.warn("Import {} was interrupted by a shutdown, marking it FAILED", execution.getId());
            jobOperator.recover(execution);
        }
    }
}
