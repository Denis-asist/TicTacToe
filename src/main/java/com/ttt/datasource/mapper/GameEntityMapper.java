package com.ttt.datasource.mapper;

import com.ttt.datasource.model.GameEntity;
import com.ttt.domain.model.Board;
import com.ttt.domain.model.Game;

import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;


public class GameEntityMapper {

    public GameEntity toEntity(Game game) {
        String uuid = game.getUUID().toString();
        String field = matrixToString(game.getBoard().getMatrix());

        String symbolPlayer1 = game.getSymbolPlayer1().toString();
        String symbolPlayer2 = game.getSymbolPlayer2().toString();

        GameEntity entity = new GameEntity(uuid, field, game.getPlayer1(), game.getPlayer2(), symbolPlayer1, symbolPlayer2);

        return entity;
    }

    public Game toGame(GameEntity entity) {
        UUID uuid = UUID.fromString(entity.getUuid());
        int[][] matrix = stringToMatrix(entity.getField());

        Board board = new Board();
        board.setMatrix(matrix);

        Game game = new Game();
        game.setBoard(board);
        game.setUUID(uuid);

        return game;
    }

    private String matrixToString(int[][] field) {
        // "1,0 1 -1 0 0 0 ..."
        return Arrays.stream(field)
                .flatMapToInt(Arrays::stream)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(","));
    }

    private int[][] stringToMatrix(String str) {
        String[] parts = str.split(",");
        int[][] matrix = new int[3][3];
        for (int i = 0; i < 9; i++) {
            matrix[i/3][i%3] = Integer.parseInt(parts[i]);
        }
        return matrix;
    }
}