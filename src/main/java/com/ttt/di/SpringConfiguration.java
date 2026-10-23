package com.ttt.di;

import com.ttt.datasource.mapper.GameEntityMapper;
import com.ttt.datasource.repository.GameRepository;
import com.ttt.datasource.repository.impl.GameRepositoryImpl;
import com.ttt.datasource.repository.GameStorage;
import com.ttt.datasource.repository.impl.GameRepositoryPostgre;
import com.ttt.datasource.repository.impl.UserRepository;
import com.ttt.domain.service.impl.GameServiceImpl;
import com.ttt.domain.service.impl.MinimaxService;
import com.ttt.web.mapper.WebGameMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringConfiguration {

    @Bean
    public GameServiceImpl gameService(GameRepository gameRepository, UserRepository userRepository, MinimaxService minimaxService) {
        return new GameServiceImpl(gameRepository, userRepository, minimaxService);
    }

    @Bean
    public GameRepository gameRepository(GameRepositoryPostgre gameRepositoryPostgre, GameEntityMapper gameEntityMapper) {
        return new GameRepositoryImpl(gameRepositoryPostgre, gameEntityMapper);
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
