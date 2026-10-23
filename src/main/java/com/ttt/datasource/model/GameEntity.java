package com.ttt.datasource.model;

import jakarta.persistence.*;

@Entity
@Table(name = "game_entities")
public class GameEntity {
    @Id
    @Column(name = "uuid")
    private String uuid;
    @Column(name = "field")
    private String field;

    @OneToOne
    private User player1;
    @OneToOne
    private User player2;

    @Column(name = "symbol_player_1")
    private String symbolPlayer1;
    @Column(name = "symbol_player_2")
    private String symbolPlayer2;


    // todo ap 5/10 Users or Strings?
    // todo ap 6/10 update Game for User

    public GameEntity(String uuid, String field) {
        this.uuid = uuid;
        this.field = field;
    }

    public GameEntity(String uuid, String field, User player1, User player2, String symbolPlayer1, String symbolPlayer2) {
        this.uuid = uuid;
        this.field = field;
        this.player1 = player1;
        this.player2 = player2;
        this.symbolPlayer1 = symbolPlayer1;
        this.symbolPlayer2 = symbolPlayer2;
    }

    public GameEntity() {}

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
