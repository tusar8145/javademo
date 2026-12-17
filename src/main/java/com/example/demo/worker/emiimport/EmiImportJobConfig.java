package com.example.demo.worker.emiimport;

import com.example.demo.payment.EmiPaymentRejectedException;
import com.example.demo.worker.TempFileCleanupListener;
import java.nio.file.Path;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class EmiImportJobConfig {

    public static final String JOB_NAME = "emiImportJob";
    // User import e 1000. Ekhane protiti row e kayekta query lage (lock, duplicate check, insert, update),
    // ar chunk e ekta row reject hole puro chunk ek ek kore abar chole. Tai chunk choto.
    private static final int CHUNK_SIZE = 100;
    private static final int SKIP_LIMIT = 1000;

    // ---------- JOB ----------
    @Bean
    public Job emiImportJob(JobRepository jobRepository, Step emiImportStep) {
        return new JobBuilder(JOB_NAME, jobRepository)
                .listener(new TempFileCleanupListener())
                .start(emiImportStep)
                .build();
    }

    // ---------- STEP: read -> process -> write, 100 row er chunk e ----------
    @Bean
    public Step emiImportStep(JobRepository jobRepository,
                              PlatformTransactionManager transactionManager,
                              EmiExcelReader emiExcelReader,
                              EmiPaymentWriter emiPaymentWriter) {
        return new StepBuilder("emiImportStep", jobRepository)
                .<EmiRow, EmiPaymentItem>chunk(CHUNK_SIZE)
                .transactionManager(transactionManager)
                .reader(emiExcelReader)
                .processor(new EmiRowProcessor())
                .writer(emiPaymentWriter)
                .faultTolerant()
                .skip(InvalidEmiRowException.class,        // Excel e vul data (processor e dhore)
                      EmiPaymentRejectedException.class)   // loan nai, duplicate, vul amount (writer e dhore)
                .skipLimit(SKIP_LIMIT)                     // eto er beshi row skip hole job FAILED
                .listener(new EmiImportSkipLogger())       // kon row keno skip holo log e dekhay
                .build();
    }

    // ---------- READER ----------
    @Bean
    @StepScope
    public EmiExcelReader emiExcelReader(@Value("#{jobParameters['filePath']}") String filePath) {
        return new EmiExcelReader(Path.of(filePath));
    }
}
