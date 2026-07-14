package com.ttt.web.controller;

import com.ttt.web.model.GameAsList;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface GameController {

    @GetMapping(value = "/getAllGames")
    ResponseEntity<List<GameAsList>> getGamesList();

    @GetMapping(value = "/getGameByUuid/{uuid}")
    ResponseEntity<GameAsList> getGameByUuid(@PathVariable("uuid") String uuid);

    @PostMapping(value = "game/{uuid}")
    ResponseEntity<?> updateGame(@RequestBody GameAsList gameAsList, @PathVariable String uuid);
}
