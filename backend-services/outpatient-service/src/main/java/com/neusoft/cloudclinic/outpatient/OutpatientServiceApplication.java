package com.neusoft.cloudclinic.outpatient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.neusoft.cloudclinic")
public class OutpatientServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OutpatientServiceApplication.class, args);
    }
}
