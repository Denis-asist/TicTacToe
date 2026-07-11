package com.ttt.web.model;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameAsList {

    private String uuid;
    private List<List<String>> boardAsList;

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public List<List<String>> getBoardAsList() {
        return boardAsList;
    }

    public void setBoardAsList(List<List<String>> boardAsList) {
        this.boardAsList = boardAsList;
    }
}
