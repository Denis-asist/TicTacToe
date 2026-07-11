package com.ttt.web.controller;


import com.ttt.domain.model.Game;
import com.ttt.domain.service.GameService;
import com.ttt.exceptions.GameOverException;
import com.ttt.web.mapper.WebGameMapper;
import com.ttt.web.model.GameAsList;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class GameController {

    private GameService gameService;
    private WebGameMapper mapper;

    public GameController(GameService gameService, WebGameMapper mapper) {
        this.gameService = gameService;
        this.mapper = mapper;
    }

    @GetMapping
    public String welcomePage() {
        return "<h1>Welcome to Tic Tac Toe!</h1>";
    }

    @PostMapping(value = "game/{uuid}")
    public ResponseEntity<?> updateGame(@RequestBody GameAsList gameAsList, @PathVariable String uuid) {
        gameAsList.setUuid(uuid);

        Game game = mapper.toGame(gameAsList);


        try {
            Game updatedGameAfterComputerMove = gameService.updateAndGetUpdatedGame(game);

            GameAsList updatedGameAsList = mapper.toGameAsList(updatedGameAfterComputerMove);

            ResponseEntity<GameAsList> response = new ResponseEntity<>(updatedGameAsList, HttpStatus.OK);

            return response;
        } catch (GameOverException e) {
            ResponseEntity<String> response = new ResponseEntity<>("GAME OVER!", HttpStatus.OK);
            return response;        // todo ap 6/10 who won?
        }
    }


    // C        R       U       D
    // POST     GET     PUT     DELETE

}
