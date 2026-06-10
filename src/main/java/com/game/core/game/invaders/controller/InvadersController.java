package com.game.core.game.invaders.controller;

import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.invaders.dto.InvadersFinishRequest;
import com.game.core.game.invaders.dto.InvadersGameState;
import com.game.core.game.invaders.service.InvadersService;
import org.springframework.web.bind.annotation.*;

import static com.game.core.common.util.Constants.API_INVADERS;

@RestController
@RequestMapping(API_INVADERS)
public class InvadersController {

    private final InvadersService invadersService;

    public InvadersController(InvadersService invadersService) {
        this.invadersService = invadersService;
    }

    @PostMapping("/start")
    public ApiGameResponse<InvadersGameState> start(@RequestParam Long userId) {
        return invadersService.startGame(userId);
    }

    @PostMapping("/finish")
    public ApiGameResponse<InvadersGameState> finish(@RequestBody InvadersFinishRequest request) {
        return invadersService.finishGame(request);
    }
}
