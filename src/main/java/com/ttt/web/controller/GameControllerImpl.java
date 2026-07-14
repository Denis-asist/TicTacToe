package com.ttt.web.controller;


import com.ttt.domain.model.Game;
import com.ttt.domain.service.GameService;
import com.ttt.exceptions.GameOverException;
import com.ttt.exceptions.WrongMoveException;
import com.ttt.web.mapper.WebGameMapper;
import com.ttt.web.model.GameAsList;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class GameControllerImpl implements GameController {

    private GameService gameService;
    private WebGameMapper mapper;

    public GameControllerImpl(GameService gameService, WebGameMapper mapper) {
        this.gameService = gameService;
        this.mapper = mapper;
    }

    @GetMapping(value = "/getAllGames")
    @Override
    public ResponseEntity<List<GameAsList>> getGamesList() {
        List<Game> allGames = gameService.getGamesList();

        List<GameAsList> finalList = new ArrayList<>();
        for (Game game : allGames) {
            GameAsList gameAsList = mapper.toGameAsList(game);
            finalList.add(gameAsList);
        }

        return new ResponseEntity<>(finalList, HttpStatus.OK);
    }

    @GetMapping(value = "/getGameByUuid/{uuid}")
    @Override
    public ResponseEntity<GameAsList> getGameByUuid(@PathVariable("uuid") String uuid) {


        Game game = gameService.getGameByUuid(uuid);

        GameAsList gameAsList = mapper.toGameAsList(game);

        return new ResponseEntity<>(gameAsList, HttpStatus.OK);

        // todo ap 5/10  no such game
    }

    @PostMapping(value = "game/{uuid}")
    @Override
    public ResponseEntity<?> updateGame(@RequestBody GameAsList gameAsList, @PathVariable String uuid) {
        gameAsList.setUuid(uuid);

        Game game = mapper.toGame(gameAsList);


        try {
            Game updatedGameAfterComputerMove = gameService.updateAndGetUpdatedGame(game);

            GameAsList updatedGameAsList = mapper.toGameAsList(updatedGameAfterComputerMove);

            return new ResponseEntity<>(updatedGameAsList, HttpStatus.OK);

        } catch (GameOverException e) {
            Game gameAfterGameOver = e.getGame();
            GameAsList updatedGameAsList = mapper.toGameAsList(gameAfterGameOver);

            if (e.getWinner() == 1) {
                updatedGameAsList.setMessage("Вы выиграли!");
            } else if (e.getWinner() == -1) {
                updatedGameAsList.setMessage("Компьютер победил!");
            } else if (e.getWinner() == 0) {
                updatedGameAsList.setMessage("Ничья!");
            }

            return new ResponseEntity<>(updatedGameAsList, HttpStatus.OK);
        } catch (WrongMoveException e) {
            return new ResponseEntity<>("MOVE NOT ALLOWED!", HttpStatus.BAD_REQUEST);
        }
    }

}
