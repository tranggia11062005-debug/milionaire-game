package com.trieuphu.millionaire_game_backend.config;

import com.trieuphu.millionaire_game_backend.repository.PrizeRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class PrizeCatalogConfig {
    @Bean
    ApplicationRunner initializePrizeCatalog(PrizeRepository prizes) {
        return args -> prizes.initializeDefaults();
    }
}
