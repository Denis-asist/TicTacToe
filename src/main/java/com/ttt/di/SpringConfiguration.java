package com.ttt.di;

import com.ttt.datasource.mapper.GameEntityMapper;
import com.ttt.datasource.repository.GameRepository;
import com.ttt.datasource.repository.impl.GameRepositoryImpl;
import com.ttt.datasource.repository.GameStorage;
import com.ttt.domain.service.impl.GameServiceImpl;
import com.ttt.web.mapper.WebGameMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringConfiguration {

    @Bean
    public GameServiceImpl gameService(GameRepository gameRepository) {
        return new GameServiceImpl(gameRepository);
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
