package com.ttt.domain.service;

import com.ttt.datasource.repository.GameRepository;
import com.ttt.domain.model.Board;
import com.ttt.domain.model.Game;
import com.ttt.exceptions.GameOverException;


public class GameService {

    private GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public String saveGame(Game game) {
        gameRepository.saveGame(game);
        //todo validation
        return null; // todo
    }




    /*public boolean isGameOver(Board board) {
        int[][] matrix = board.getMatrix();

        boolean gameOver = true;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if  (matrix[i][j] == 0) {
                    gameOver = false;
                    break;
                }
            }
        }

        if (gameOver) {
            return true;
        }

        for (int i = 0; i < matrix.length; i++) {
            if (Arrays.sum(matrix[i][]) == 3 || Arrays.sum(matrix[i]) == -3) {
                return true;
            }
        }

        for (int j = 0; j < ; j++) {
            
        }




        return false;       // fixme
    }*/


    // todo ap 7/10 use
    public boolean isGameOver(Board board) {

        int[][] matrix = board.getMatrix();

        for (int row = 0; row < 3; row++) {
            if (matrix[row][0] != 0 &&
                    matrix[row][0] == matrix[row][1] &&
                    matrix[row][1] == matrix[row][2]) {
                return true;
            }
        }

        for (int col = 0; col < 3; col++) {
            if (matrix[0][col] != 0 &&
                    matrix[0][col] == matrix[1][col] &&
                    matrix[1][col] == matrix[2][col]) {
                return true;
            }
        }

        if (matrix[0][0] != 0 &&
                matrix[0][0] == matrix[1][1] &&
                matrix[1][1] == matrix[2][2]) {
            return true;
        }

        if (matrix[0][2] != 0 &&
                matrix[0][2] == matrix[1][1] &&
                matrix[1][1] == matrix[2][0]) {
            return true;
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (matrix[row][col] == 0) {
                    return false;
                }
            }
        }

        return true;
    }

    public Game updateAndGetUpdatedGame(Game game) throws GameOverException {

        if (!isNextMoveOk(game)) {
            // todo ap 7/10 isNextMoveOk
        }

        if (isGameOver(game.getBoard())) {
            throw new GameOverException();
        }

        Game gameWithComputerMove = nextComputerMoveByMinimax(game);

        if (isGameOver(gameWithComputerMove.getBoard())) {
            throw new GameOverException();
        }

        saveGame(gameWithComputerMove);

        return gameWithComputerMove;
    }

    public boolean isNextMoveOk(Game game) {
        Game gameFromRepository = gameRepository.getGameByUUID(game.getUUID());

        if (gameFromRepository == null) {
            return true;    // fixme ap 4/10 verify all 0 except one cell?
        }

        int[][] matrix = game.getBoard().getMatrix();
        int[][] matrixFromRepository = gameFromRepository.getBoard().getMatrix();

        int numberOfDifferences = 0;

        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] != matrixFromRepository[i][j]) {
                    if (matrix[i][j] == 0) {
                        return false;  // todo ap 4/10 make sure ok
                    }

                    numberOfDifferences++;
                    if (numberOfDifferences > 1) {
                        return false;
                    }
                }
            }
        }

        if (numberOfDifferences == 0) {
            return false;
        }

        return true;

    }

    private Game nextComputerMoveByMinimax(Game game) {
        // todo minimax
        return game;
    }


}