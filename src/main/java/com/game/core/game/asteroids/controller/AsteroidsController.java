package com.game.core.game.asteroids.controller;

import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.asteroids.dto.AsteroidsFinishRequest;
import com.game.core.game.asteroids.dto.AsteroidsGameState;
import com.game.core.game.asteroids.service.AsteroidsService;
import org.springframework.web.bind.annotation.*;

import static com.game.core.common.util.Constants.API_ASTEROIDS;

@RestController
@RequestMapping(API_ASTEROIDS)
public class AsteroidsController {

    private final AsteroidsService asteroidsService;

    public AsteroidsController(AsteroidsService asteroidsService) {
        this.asteroidsService = asteroidsService;
    }

    @PostMapping("/start")
    public ApiGameResponse<AsteroidsGameState> start(@RequestParam Long userId) {
        return asteroidsService.startGame(userId);
    }

    @PostMapping("/finish")
    public ApiGameResponse<AsteroidsGameState> finish(@RequestBody AsteroidsFinishRequest request) {
        return asteroidsService.finishGame(request);
    }
}
