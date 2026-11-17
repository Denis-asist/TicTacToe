package com.ttt.domain.service.impl;

import com.ttt.datasource.model.MyUser;
import com.ttt.datasource.repository.GameRepository;
import com.ttt.datasource.repository.impl.UserRepository;
import com.ttt.domain.model.*;
import com.ttt.domain.service.GameService;
import com.ttt.exceptions.GameOverException;
import com.ttt.exceptions.GameWaitingException;
import com.ttt.exceptions.WrongMoveException;
import com.ttt.exceptions.WrongPlayerException;
import com.ttt.web.model.Coords;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.Random;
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
        Optional<MyUser> optionalUser = userRepository.findById(playerId);
        MyUser myUser = optionalUser.get();

        game.setPlayer1(myUser);
        game.setStatus(GameStatus.TURN_PLAYER1);

        game.setSymbolPlayer1(Symbol.X);
        game.setSymbolPlayer2(Symbol.O);

        game.setUUID(UUID.randomUUID());

        Board board = new Board();
        int[][] matrix = new int[3][3];
        board.setMatrix(matrix);

        game.setBoard(board);

        gameRepository.saveGame(game);
        // todo ap 3/10 validate?

        return game.getUUID();
    }

    public UUID createGamePvp() {
        Game game = new Game();

        game.setComputerGame(false);
        game.setStatus(GameStatus.WAITING);

        game.setUUID(UUID.randomUUID());

        game.setSymbolPlayer1(Symbol.X);
        game.setSymbolPlayer2(Symbol.O);

        Board board = new Board();
        int[][] matrix = new int[3][3];
        board.setMatrix(matrix);

        game.setBoard(board);

        gameRepository.saveGame(game);
        // todo ap 3/10 validate?

        return game.getUUID();
    }


    // todo ap 5/10 mismatch between declared symbol in database and symbol in-game

    @Override
    public Game updateAndGetUpdatedGame(Coords coords) throws GameOverException, WrongMoveException, GameWaitingException, WrongPlayerException {


        Game gameFromDatabase = gameRepository.getGameByUUID(coords.getGameUuid());


        Authentication auth = SecurityContextHolder.getContext().getAuthentication();


//        if (auth != null && auth.isAuthenticated()        // todo ap 4/10 needed?
//                && !(auth instanceof AnonymousAuthenticationToken)) {


        GameStatus status = gameFromDatabase.getStatus();

        if (status == GameStatus.WAITING) {
            throw new GameWaitingException();
        }


        Object principal = auth.getPrincipal();
        UUID uuidWhoMadeRequest = (UUID) principal;


        MyUser player1 = gameFromDatabase.getPlayer1();
        SimpleUser simplePlayer1 = new SimpleUser(player1.getId(), player1.getLogin(), player1.getPassword());



        MyUser player2 = gameFromDatabase.getPlayer2();

        SimpleUser simplePlayer2 = null;
        if (player2 != null) {
            simplePlayer2 = new SimpleUser(player2.getId(), player2.getLogin(), player2.getPassword());
        }





        if (!minimaxService.isNextMoveOk(gameFromDatabase, coords)) {
            throw new WrongMoveException();
        }



        switch (status) {
            case VICTORY_PLAYER1:
                throw new GameOverException(gameFromDatabase, 1);
            case VICTORY_PLAYER2:
                throw new GameOverException(gameFromDatabase, -1);
            case DRAW:
                throw new GameOverException(gameFromDatabase, 0);

            case TURN_PLAYER1:

                if (!uuidWhoMadeRequest.equals(simplePlayer1.getId())) {
                    throw new WrongPlayerException();
                }


                gameFromDatabase.getBoard().getMatrix()[coords.getRow()][coords.getCol()] = 1;  // todo ap 4/10 game.getSymbolPlayer1()
                if (!gameFromDatabase.isComputerGame()) {
                    gameFromDatabase.setStatus(GameStatus.TURN_PLAYER2);
                }
                break;
            case TURN_PLAYER2:


                if (!uuidWhoMadeRequest.equals(simplePlayer2.getId())) {
                    throw new WrongPlayerException();
                }


                gameFromDatabase.getBoard().getMatrix()[coords.getRow()][coords.getCol()] = -1;
                gameFromDatabase.setStatus(GameStatus.TURN_PLAYER1);
                break;
        }






        if (minimaxService.isGameOver(gameFromDatabase.getBoard()) == 1) {
            gameFromDatabase.setStatus(GameStatus.VICTORY_PLAYER1);
            gameRepository.saveGame(gameFromDatabase);
            throw new GameOverException(gameFromDatabase, 1);
        } else if (minimaxService.isGameOver(gameFromDatabase.getBoard()) == -1) {
            gameFromDatabase.setStatus(GameStatus.VICTORY_PLAYER2);
            gameRepository.saveGame(gameFromDatabase);
            throw new GameOverException(gameFromDatabase, -1);
        } else if (minimaxService.isGameOver(gameFromDatabase.getBoard()) == 0) {
            gameFromDatabase.setStatus(GameStatus.DRAW);
            gameRepository.saveGame(gameFromDatabase);
            throw new GameOverException(gameFromDatabase, 0);
        }

        Game gameAfterMove = gameFromDatabase;

//        // todo ap 5/10 status null or other?
//        if (!game.isComputerGame()) {
//            if (game.getStatus() == GameStatus.TURN_PLAYER2) {
//                game.setStatus(GameStatus.TURN_PLAYER1);
//            } else if (game.getStatus() == GameStatus.TURN_PLAYER1) {
//                game.setStatus(GameStatus.TURN_PLAYER2);
//            }
//            saveGame(game);
//            return game;
//        }


        if (gameFromDatabase.isComputerGame()) {
            Game gameWithComputerMove = minimaxService.nextComputerMoveByMinimax(gameFromDatabase);

            if (minimaxService.isGameOver(gameWithComputerMove.getBoard()) == 1) {
                gameWithComputerMove.setStatus(GameStatus.VICTORY_PLAYER1);
                gameRepository.saveGame(gameWithComputerMove);
                throw new GameOverException(gameWithComputerMove, 1);
            } else if (minimaxService.isGameOver(gameWithComputerMove.getBoard()) == -1) {
                gameWithComputerMove.setStatus(GameStatus.VICTORY_PLAYER2);
                gameRepository.saveGame(gameWithComputerMove);
                throw new GameOverException(gameWithComputerMove, -1);
            } else if (minimaxService.isGameOver(gameWithComputerMove.getBoard()) == 0) {
                gameWithComputerMove.setStatus(GameStatus.DRAW);
                gameRepository.saveGame(gameWithComputerMove);
                throw new GameOverException(gameWithComputerMove, 0);
            }


            gameAfterMove = gameWithComputerMove;

        }

        saveGame(gameAfterMove);
        return gameAfterMove;

    }


    @Override
    public List<Game> getGamesList() {
        return gameRepository.getAllGames();
    }

    @Override
    public Game getGameByUuid(String uuid) {
        return gameRepository.getGameByUUID(UUID.fromString(uuid));
    }

    // todo ap 5/10 дать обратную связь об успешном присоединении на фронте?
    @Override
    public void userJoinsGame(String userUuidAsString, String gameUuidAsString) {

        UUID userUuid = UUID.fromString(userUuidAsString);
        UUID gameUuid = UUID.fromString(gameUuidAsString);

        MyUser myUser = userRepository.findById(userUuid).get();        // todo ap 5/10 null check?
        Game game = gameRepository.getGameByUUID(gameUuid);

        if (game.getPlayer1() != null) {
            game.setPlayer2(myUser);
            game.setStatus(GameStatus.TURN_PLAYER1);
        } else if (game.getPlayer2() != null) {
            game.setPlayer1(myUser);
            game.setStatus(GameStatus.TURN_PLAYER1);
        } else {
            Random random = new Random();
            if (random.nextInt(2) == 0) {
                game.setPlayer1(myUser);
            } else {
                game.setPlayer2(myUser);
            }
        }   // todo ap 6/10 player1 and player2 != null

        gameRepository.saveGame(game);


        // todo ap 5/10 cascade to User

    }

}