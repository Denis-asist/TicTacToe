package com.ttt.domain.service.impl;

import com.ttt.datasource.model.User;
import com.ttt.datasource.repository.GameRepository;
import com.ttt.datasource.repository.impl.UserRepository;
import com.ttt.domain.model.Board;
import com.ttt.domain.model.Game;
import com.ttt.domain.model.GameStatus;
import com.ttt.domain.model.Symbol;
import com.ttt.domain.service.GameService;
import com.ttt.exceptions.GameOverException;
import com.ttt.exceptions.WrongMoveException;
import com.ttt.datasource.repository.impl.GameRepositoryPostgre;
import com.ttt.web.model.Coords;
import com.ttt.web.model.GameAsList;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public class GameServiceImpl implements GameService {

    private GameRepository gameRepository;
    private UserRepository userRepository;
    private MinimaxService minimaxService;

//    public GameServiceImpl(GameRepository gameRepository) {
//        this.gameRepository = gameRepository;
//    }


    public GameServiceImpl(GameRepository gameRepository, UserRepository userRepository, MinimaxService minimaxService) {
        this.gameRepository = gameRepository;
        this.userRepository = userRepository;
        this.minimaxService = minimaxService;
    }

    @Override
    public void saveGame(Game game) {
        gameRepository.saveGame(game);
    }


    public UUID createGame(boolean isComputerGame, UUID userUuid) {
        UUID gameUuid;
        if (isComputerGame) {
            gameUuid = createGameWithComputer(userUuid);
        } else {
            gameUuid = createGamePvp();
        }
        return gameUuid;
    }

    public UUID createGameWithComputer(UUID playerId) {
        Game game = new Game();

        game.setComputerGame(true);

        // todo ap 4/10 optional validation
        Optional<User> optionalUser = userRepository.findById(playerId);
        User user = optionalUser.get();

        game.setPlayer1(user);
        game.setStatus(GameStatus.TURN_PLAYER1);
        if (r.nextInt(1) == 0) {
            game.setSymbolPlayer1(Symbol.X);
            game.setSymbolPlayer2(Symbol.O);
        } else {
            game.setSymbolPlayer1(Symbol.O);
            game.setSymbolPlayer2(Symbol.X);
        }

        game.setUUID(UUID.randomUUID());

        // todo ap 7/10 waiting computer game?

        Board board = new Board();
        int[][] matrix = new int[3][3];
        board.setMatrix(matrix);

        game.setBoard(board);
        // todo ap 8/10 add players?

        gameRepository.saveGame(game);
        // todo ap 3/10 validate?

        return game.getUUID();
    }

    public UUID createGamePvp() {
        Game game = new Game();

        game.setComputerGame(false);
        game.setStatus(GameStatus.WAITING);

        game.setUUID(UUID.randomUUID());

        // todo ap 7/10 waiting computer game?

        Board board = new Board();
        int[][] matrix = new int[3][3];
        board.setMatrix(matrix);

        game.setBoard(board);
        // todo ap 8/10 add players?

        gameRepository.saveGame(game);
        // todo ap 3/10 validate?

        return game.getUUID();
    }

    @Override
    public Game updateAndGetUpdatedGame(Coords coords) throws GameOverException, WrongMoveException {




        if (!minimaxService.isNextMoveOk(game)) {
            throw new WrongMoveException();
        }

        // todo ap 3/10 save finished game?

        if (minimaxService.isGameOver(game.getBoard()) == 1) {
            throw new GameOverException(game, 1);
        } else if (minimaxService.isGameOver(game.getBoard()) == -1) {
            throw new GameOverException(game, -1);
        } else if (minimaxService.isGameOver(game.getBoard()) == 0) {
            throw new GameOverException(game, 0);
        }

        // todo ap 5/10 status null or other?
        if (!game.isComputerGame()) {
            if (game.getStatus() == GameStatus.TURN_PLAYER2) {
                game.setStatus(GameStatus.TURN_PLAYER1);
            } else if (game.getStatus() == GameStatus.TURN_PLAYER1) {
                game.setStatus(GameStatus.TURN_PLAYER2);
            }
            saveGame(game);
            return game;
        }

        Game gameWithNextMove = minimaxService.nextComputerMoveByMinimax(game);

        if (minimaxService.isGameOver(game.getBoard()) == 1) {
            throw new GameOverException(game, 1);
        } else if (minimaxService.isGameOver(game.getBoard()) == -1) {
            throw new GameOverException(game, -1);
        } else if (minimaxService.isGameOver(game.getBoard()) == 0) {
            throw new GameOverException(game, 0);
        }

        saveGame(gameWithNextMove);

        return gameWithNextMove;
    }


    @Override
    public List<Game> getGamesList() {
        return gameRepository.getAllGames();
    }

    @Override
    public Game getGameByUuid(String uuid) {
        return gameRepository.getGameByUUID(UUID.fromString(uuid));
    }

    @Override
    public void userJoinsGame(String userUuid, Game game) {

        UUID uuid = UUID.fromString(userUuid);
        User user = userRepository.findById(uuid).get();

        if (game.getPlayer1() == null) {
            game.setPlayer1(user);
        } else if (game.getPlayer2() == null) {
            game.setPlayer2(user);
            game.setStatus(GameStatus.TURN_PLAYER1);
        }

        gameRepository.saveGame(game);


        // todo ap 5/10 cascade to User
        // todo ap 6/10 else

    }

}