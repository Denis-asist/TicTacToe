package com.ttt.domain.service;

import com.ttt.domain.model.Game;
import com.ttt.exceptions.GameOverException;
import com.ttt.exceptions.WrongMoveException;

import java.util.List;

public interface GameService {

    void saveGame(Game game);

    Game updateAndGetUpdatedGame(Game game) throws GameOverException, WrongMoveException;

    List<Game> getGamesList();

    Game getGameByUuid(String uuid);
}
