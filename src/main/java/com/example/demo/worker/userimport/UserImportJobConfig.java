package com.example.demo.worker.userimport;

import com.example.demo.worker.TempFileCleanupListener;
import java.nio.file.Path;
import javax.sql.DataSource;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class UserImportJobConfig {

    public static final String JOB_NAME = "userImportJob";
    private static final int CHUNK_SIZE = 1000;
    private static final int SKIP_LIMIT = 1000;

    // ---------- JOB: puro kaj ----------
    @Bean
    public Job userImportJob(JobRepository jobRepository, Step userImportStep) {
        return new JobBuilder(JOB_NAME, jobRepository)
                .listener(new TempFileCleanupListener()) // sesh hole temp file muche fele
                .start(userImportStep)
                .build();
    }

    // ---------- STEP: read -> process -> write, 1000 row er chunk e ----------
    @Bean
    public Step userImportStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               UserExcelReader userExcelReader,
                               ItemProcessor<UserRow, UserRow> userRowProcessor,
                               JdbcBatchItemWriter<UserRow> userRowWriter) {
        return new StepBuilder("userImportStep", jobRepository)
                .<UserRow, UserRow>chunk(CHUNK_SIZE)
                .transactionManager(transactionManager)
                .reader(userExcelReader)
                .processor(userRowProcessor)
                .writer(userRowWriter)
                .faultTolerant()
                .skip(InvalidUserRowException.class) // vul row skip koro
                .skipLimit(SKIP_LIMIT)                // eto er beshi vul hole job FAILED
                .build();
    }

    // ---------- READER ----------
    // @StepScope: protiti job run er jonno notun reader toiri hoy,
    // ar jobParameters theke file er path pay.
    @Bean
    @StepScope
    public UserExcelReader userExcelReader(@Value("#{jobParameters['filePath']}") String filePath) {
        return new UserExcelReader(Path.of(filePath));
    }

    // ---------- PROCESSOR: protiti row er validation ----------
    @Bean
    public ItemProcessor<UserRow, UserRow> userRowProcessor() {
        return row -> {
            if (row.name().isEmpty()) {
                throw new InvalidUserRowException("Name is empty: " + row);
            }
            if (!row.email().contains("@")) {
                throw new InvalidUserRowException("Invalid email: " + row);
            }
            return row;
        };
    }

    // ---------- WRITER: 1000 row ekshathe INSERT ----------
    @Bean
    public JdbcBatchItemWriter<UserRow> userRowWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<UserRow>()
                .dataSource(dataSource)
                .sql("INSERT INTO users (name, email) VALUES (?, ?)")
                .itemPreparedStatementSetter((row, ps) -> {
                    ps.setString(1, row.name());
                    ps.setString(2, row.email());
                })
                .build();
    }
}
