package com.game.core.game.tanks.controller;

import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.tanks.dto.TankFinishRequest;
import com.game.core.game.tanks.dto.TankGameState;
import com.game.core.game.tanks.service.TankService;
import org.springframework.web.bind.annotation.*;

import static com.game.core.common.util.Constants.API_TANKS;

@RestController
@RequestMapping(API_TANKS)
public class TankController {

    private final TankService tankService;

    public TankController(TankService tankService) {
        this.tankService = tankService;
    }

    @PostMapping("/start")
    public ApiGameResponse<TankGameState> start(
            @RequestParam Long userId,
            @RequestParam(required = false, defaultValue = "VS_AI") String gameMode
    ) {
        return tankService.startGame(userId, gameMode);
    }

    @PostMapping("/finish")
    public ApiGameResponse<TankGameState> finish(@RequestBody TankFinishRequest request) {
        return tankService.finishGame(request);
    }
}
