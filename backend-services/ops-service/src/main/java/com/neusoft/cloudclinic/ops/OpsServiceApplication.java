package com.neusoft.cloudclinic.ops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.neusoft.cloudclinic.ops", "com.neusoft.cloudclinic.common"})
@EntityScan({"com.neusoft.cloudclinic.ops.domain", "com.neusoft.cloudclinic.common.domain"})
@EnableJpaRepositories({"com.neusoft.cloudclinic.ops.repository", "com.neusoft.cloudclinic.common.repository"})
public class OpsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpsServiceApplication.class, args);
    }
}
