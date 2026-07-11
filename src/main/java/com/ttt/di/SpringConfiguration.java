package com.ttt.di;

import com.ttt.datasource.mapper.GameEntityMapper;
import com.ttt.datasource.repository.GameRepository;
import com.ttt.datasource.repository.GameRepositoryImpl;
import com.ttt.datasource.repository.GameStorage;
import com.ttt.domain.service.GameService;
import com.ttt.web.mapper.WebGameMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringConfiguration {

    @Bean
    public GameService gameService(GameRepository gameRepository) {
        return new GameService(gameRepository);
    }

    @Bean
    public GameRepository gameRepository(GameStorage gameStorage, GameEntityMapper gameEntityMapper) {
        return new GameRepositoryImpl(gameStorage, gameEntityMapper);
    }

    @Bean
    public GameStorage gameStorage() {
        return new GameStorage();
    }

    @Bean
    public GameEntityMapper gameEntityMapper() {
        return new GameEntityMapper();
    }

    @Bean
    public WebGameMapper webGameMapper() {
        return new WebGameMapper();
    }
}
