package com.bajaj.qualifier;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BajajQualifierJavaApplication implements CommandLineRunner {

    private final QualifierService qualifierService;

    public BajajQualifierJavaApplication(QualifierService qualifierService) {
        this.qualifierService = qualifierService;
    }

    public static void main(String[] args) {
        SpringApplication.run(BajajQualifierJavaApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // This runs on startup, no controller needed
        qualifierService.executeAssignmentFlow();
    }
}
