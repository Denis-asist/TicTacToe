package com.ttt.datasource.model;

public class GameEntity {

    private String uuid;
    private String field;       //   "1 0 1 0 0 -1 1 0 0"

    public GameEntity(String uuid, String field) {
        this.uuid = uuid;
        this.field = field;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }
}
