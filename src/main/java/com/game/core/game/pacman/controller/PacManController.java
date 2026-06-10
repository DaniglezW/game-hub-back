package com.game.core.game.pacman.controller;

import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.pacman.dto.PacManFinishRequest;
import com.game.core.game.pacman.dto.PacManGameState;
import com.game.core.game.pacman.service.PacManService;
import org.springframework.web.bind.annotation.*;

import static com.game.core.common.util.Constants.API_PACMAN;

@RestController
@RequestMapping(API_PACMAN)
public class PacManController {

    private final PacManService pacManService;

    public PacManController(PacManService pacManService) {
        this.pacManService = pacManService;
    }

    @PostMapping("/start")
    public ApiGameResponse<PacManGameState> start(@RequestParam Long userId) {
        return pacManService.startGame(userId);
    }

    @PostMapping("/finish")
    public ApiGameResponse<PacManGameState> finish(@RequestBody PacManFinishRequest request) {
        return pacManService.finishGame(request);
    }
}
