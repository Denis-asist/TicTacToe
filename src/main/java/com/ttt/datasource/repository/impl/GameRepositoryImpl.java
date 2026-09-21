package com.ttt.datasource.repository.impl;

import com.ttt.datasource.mapper.GameEntityMapper;
import com.ttt.datasource.model.GameEntity;
import com.ttt.datasource.repository.GameRepository;
import com.ttt.datasource.repository.GameStorage;
import com.ttt.domain.model.Game;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public class GameRepositoryImpl extends CrudRepository implements GameRepository {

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

        if (gameEntity.getField() == null) return null;

        Game game = mapper.toGame(gameEntity);
        return game;
    }

    @Override
    public void saveGame(Game game) {

        GameEntity gameEntity = mapper.toEntity(game);

        gameStorage.saveGameEntity(gameEntity);
    }

    @Override
    public List<Game> getAllGames() {
        List<GameEntity> gameEntities = gameStorage.getAllGames();
        List<Game> games = new ArrayList<>();
        for (GameEntity gameEntity : gameEntities) {
            Game game = mapper.toGame(gameEntity);
            games.add(game);
        }
        return games;
    }

    // Game game = repository.getGameByUUID(2);


    // 1 - game1
    // 2 - game2
    // 3 - game3

    // game1, game2, game3

}
