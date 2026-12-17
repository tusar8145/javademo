package com.example.demo.worker;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// App crash/restart hole cholte thaka job DB te "STARTED" hoye atke thake.
// App abar start hole oigulo FAILED mark kori, jate restart API diye chalano jay.
// List<Job>: Spring sob Job bean (userImportJob, emiImportJob) ekta list e dey.
@Component
public class JobRecovery {

    private static final Logger log = LoggerFactory.getLogger(JobRecovery.class);

    private final JobRepository jobRepository;
    private final JobOperator jobOperator;
    private final List<Job> jobs;

    public JobRecovery(JobRepository jobRepository, JobOperator jobOperator, List<Job> jobs) {
        this.jobRepository = jobRepository;
        this.jobOperator = jobOperator;
        this.jobs = jobs;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void markCrashedJobsAsFailed() {
        for (Job job : jobs) {
            for (JobExecution execution : jobRepository.findRunningJobExecutions(job.getName())) {
                log.warn("{} {} was interrupted by a shutdown, marking it FAILED", job.getName(), execution.getId());
                jobOperator.recover(execution);
            }
        }
    }
}
