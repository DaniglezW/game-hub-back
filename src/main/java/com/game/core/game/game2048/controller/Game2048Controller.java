package com.game.core.game.game2048.controller;

import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.game2048.dto.Game2048FinishRequest;
import com.game.core.game.game2048.dto.Game2048GameState;
import com.game.core.game.game2048.service.Game2048Service;
import org.springframework.web.bind.annotation.*;

import static com.game.core.common.util.Constants.API_GAME2048;

@RestController
@RequestMapping(API_GAME2048)
public class Game2048Controller {

    private final Game2048Service game2048Service;

    public Game2048Controller(Game2048Service game2048Service) {
        this.game2048Service = game2048Service;
    }

    @PostMapping("/start")
    public ApiGameResponse<Game2048GameState> start(@RequestParam Long userId) {
        return game2048Service.startGame(userId);
    }

    @PostMapping("/finish")
    public ApiGameResponse<Game2048GameState> finish(@RequestBody Game2048FinishRequest request) {
        return game2048Service.finishGame(request);
    }
}
