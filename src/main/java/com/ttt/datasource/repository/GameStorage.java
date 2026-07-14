package com.ttt.datasource.repository;

import com.ttt.datasource.model.GameEntity;
import com.ttt.domain.model.Game;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GameStorage {

    private Map<String, String> games = new ConcurrentHashMap<>();

    // game1, game2, game3

    // 777 - game1
    // 888 - game2
    // 999 - game3

    public GameEntity getGameEntityByUUID(String uuid)
    {


        String board = games.get(uuid);

        GameEntity gameEntity = new GameEntity(uuid, board);

        return gameEntity;
    }

    public void saveGameEntity(GameEntity gameEntity) {
        String uuid = gameEntity.getUuid();
        String board = gameEntity.getField();
        games.put(uuid, board);
    }

    public List<GameEntity> getAllGames() {
        List<GameEntity> gameEntities = new ArrayList<>();

        for (Map.Entry<String, String> entry : games.entrySet()) {
            GameEntity gameEntity = new GameEntity(entry.getKey(), entry.getValue());
            gameEntities.add(gameEntity);
        }

        return gameEntities;
    }
}
