package com.ttt.domain.model;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class Game {

    private UUID uuid;
    private Board board;

    public Game() {}

    public UUID getUUID() {
        return uuid;
    }

    public void setUUID(UUID uuid) {
        this.uuid = uuid;
    }

    public void setBoard(Board board) {
        this.board = board;
    }

    public Board getBoard() {
        return board;
    }
}
