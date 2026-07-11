package com.ttt.datasource.repository;

import com.ttt.datasource.mapper.GameEntityMapper;
import com.ttt.datasource.model.GameEntity;
import com.ttt.domain.model.Game;

import java.util.UUID;


public class GameRepositoryImpl implements GameRepository {

    private GameStorage gameStorage;
    private GameEntityMapper mapper;


    public GameRepositoryImpl(GameStorage gameStorage, GameEntityMapper mapper) {
        this.gameStorage = gameStorage;
        this.mapper = mapper;
    }

    @Override
    public Game getGameByUUID(UUID uuid)
    {
        GameEntity gameEntity = gameStorage.getGameEntityByUUID(uuid.toString());

        if (gameEntity.getField() == null) return null; // fixme ap 4/10

        Game game = mapper.toGame(gameEntity);
        return game;
    }

    @Override
    public void saveGame(Game game) {

        GameEntity gameEntity = mapper.toEntity(game);

        gameStorage.saveGameEntity(gameEntity);
    }

    // Game game = repository.getGameByUUID(2);


    // 1 - game1
    // 2 - game2
    // 3 - game3

    // game1, game2, game3

}
