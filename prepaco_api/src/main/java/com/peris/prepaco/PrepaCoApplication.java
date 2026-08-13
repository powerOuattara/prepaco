package com.peris.prepaco;

import com.peris.prepaco.config.AppProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Point d'entrée de l'application PrePaCo API.
 */
@Slf4j
@SpringBootApplication
@EnableJpaAuditing
@EnableTransactionManagement
@EnableConfigurationProperties(AppProperties.class)
public class PrepaCoApplication {

    public static void main(String[] args) {
        SpringApplication.run(PrepaCoApplication.class, args);
        log.info("PrePaCo API démarrée avec succès !");
    }
}
