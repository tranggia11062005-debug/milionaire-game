package com.trieuphu.millionaire_game_backend.config;

import com.trieuphu.millionaire_game_backend.repository.DifficultyRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class QuestionCatalogConfig {
    @Bean
    ApplicationRunner initializeDifficultyCatalog(DifficultyRepository difficulties) {
        return args -> difficulties.initializeDefaults();
    }
}
