package com.ttt.domain.service.impl;

import com.ttt.datasource.repository.GameRepository;
import com.ttt.domain.model.Board;
import com.ttt.domain.model.Game;
import com.ttt.domain.service.GameService;
import com.ttt.exceptions.GameOverException;
import com.ttt.exceptions.WrongMoveException;

import java.util.List;
import java.util.UUID;


public class GameServiceImpl implements GameService {

    private GameRepository gameRepository;

    public GameServiceImpl(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }


    @Override
    public void saveGame(Game game) {
        gameRepository.saveGame(game);
        //todo ap 3/10 validation
    }


    public int isGameOver(Board board) {

        int[][] matrix = board.getMatrix();

        for (int row = 0; row < 3; row++) {
            if (matrix[row][0] != 0 &&
                    matrix[row][0] == matrix[row][1] &&
                    matrix[row][1] == matrix[row][2]) {
                if (matrix[row][0] == 1) {
                    return 1;
                } else  {
                    return -1;
                }
            }
        }

        for (int col = 0; col < 3; col++) {
            if (matrix[0][col] != 0 &&
                    matrix[0][col] == matrix[1][col] &&
                    matrix[1][col] == matrix[2][col]) {
                if (matrix[0][col] == 1) {
                    return 1;
                } else  {
                    return -1;
                }
            }
        }

        if (matrix[0][0] != 0 &&
                matrix[0][0] == matrix[1][1] &&
                matrix[1][1] == matrix[2][2]) {
            if (matrix[0][0] == 1) {
                return 1;
            } else  {
                return -1;
            }
        }

        if (matrix[0][2] != 0 &&
                matrix[0][2] == matrix[1][1] &&
                matrix[1][1] == matrix[2][0]) {
            if (matrix[0][2] == 1) {
                return 1;
            } else  {
                return -1;
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (matrix[row][col] == 0) {
                    return 2;
                }
            }
        }

        return 0;
    }

    @Override
    public Game updateAndGetUpdatedGame(Game game) throws GameOverException, WrongMoveException {

        if (!isNextMoveOk(game)) {
            throw new WrongMoveException();
        }

        if (isGameOver(game.getBoard()) == 1) {
            throw new GameOverException(game, 1);
        } else if (isGameOver(game.getBoard()) == -1) {
            throw new GameOverException(game, -1);
        } else if (isGameOver(game.getBoard()) == 0) {
            throw new GameOverException(game, 0);
        }

        Game gameWithComputerMove = nextComputerMoveByMinimax(game);

        if (isGameOver(game.getBoard()) == 1) {
            throw new GameOverException(game, 1);
        } else if (isGameOver(game.getBoard()) == -1) {
            throw new GameOverException(game, -1);
        } else if (isGameOver(game.getBoard()) == 0) {
            throw new GameOverException(game, 0);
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

        int[][] matrix = game.getBoard().getMatrix();

        int[][] matrixAfterComputerMove = makeBestMove(matrix, -1);

        game.getBoard().setMatrix(matrixAfterComputerMove);

        return game;    // todo ap 3/10 needed?
    }

    public int[][] makeBestMove(int[][] board, int player) {
        int[][] copy = deepCopy(board);

        int bestScore = Integer.MIN_VALUE;
        int bestRow = -1;
        int bestCol = -1;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (copy[i][j] == 0) {
                    copy[i][j] = player;
                    int score = minimax(copy, false, player);
                    copy[i][j] = 0;

                    if (score > bestScore) {
                        bestScore = score;
                        bestRow = i;
                        bestCol = j;
                    }
                }
            }
        }

        if (bestRow != -1) {
            copy[bestRow][bestCol] = player;
        }

        return copy;
    }

    private int minimax(int[][] board, boolean isMaximizing, int aiPlayer) {
        int winner = getWinner(board);
        if (winner != 0) {
            return winner == aiPlayer ? 10 : -10;
        }
        if (isFull(board)) {
            return 0;
        }

        int currentPlayer = isMaximizing ? aiPlayer : -aiPlayer;

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (board[i][j] == 0) {
                        board[i][j] = currentPlayer;
                        best = Math.max(best, minimax(board, false, aiPlayer));
                        board[i][j] = 0;
                    }
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (board[i][j] == 0) {
                        board[i][j] = currentPlayer;
                        best = Math.min(best, minimax(board, true, aiPlayer));
                        board[i][j] = 0;
                    }
                }
            }
            return best;
        }
    }

    private int getWinner(int[][] b) {
        for (int i = 0; i < 3; i++) {
            int row = b[i][0] + b[i][1] + b[i][2];
            if (row == 3) return 1;
            if (row == -3) return -1;
        }

        for (int j = 0; j < 3; j++) {
            int col = b[0][j] + b[1][j] + b[2][j];
            if (col == 3) return 1;
            if (col == -3) return -1;
        }

        int diag1 = b[0][0] + b[1][1] + b[2][2];
        int diag2 = b[0][2] + b[1][1] + b[2][0];

        if (diag1 == 3 || diag2 == 3) return 1;
        if (diag1 == -3 || diag2 == -3) return -1;

        return 0;
    }

    private boolean isFull(int[][] board) {
        for (int[] row : board) {
            for (int cell : row) {
                if (cell == 0) return false;
            }
        }
        return true;
    }

    private int[][] deepCopy(int[][] board) {
        int[][] copy = new int[3][3];
        for (int i = 0; i < 3; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, 3);
        }
        return copy;
    }

    @Override
    public List<Game> getGamesList() {
        return gameRepository.getAllGames();
    }

    @Override
    public Game getGameByUuid(String uuid) {
        return gameRepository.getGameByUUID(UUID.fromString(uuid));
    }
}