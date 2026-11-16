package com.ttt.domain.service;

import com.ttt.domain.model.Game;
import com.ttt.exceptions.GameOverException;
import com.ttt.exceptions.GameWaitingException;
import com.ttt.exceptions.WrongMoveException;
import com.ttt.exceptions.WrongPlayerException;
import com.ttt.web.model.Coords;

import java.util.List;
import java.util.UUID;

public interface GameService {

    void saveGame(Game game);

    Game updateAndGetUpdatedGame(Coords coords) throws GameOverException, WrongMoveException, GameWaitingException, WrongPlayerException;

    List<Game> getGamesList();

    Game getGameByUuid(String uuid);

    void userJoinsGame(String userUUID, String gameUUIDAsString);

    UUID createGame(boolean isComputerGame, UUID userUuid);
}


