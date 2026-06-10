package com.game.core.game.tron.controller;

import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.tron.dto.TronFinishRequest;
import com.game.core.game.tron.dto.TronGameState;
import com.game.core.game.tron.service.TronService;
import org.springframework.web.bind.annotation.*;

import static com.game.core.common.util.Constants.API_TRON;

@RestController
@RequestMapping(API_TRON)
public class TronController {

    private final TronService tronService;

    public TronController(TronService tronService) {
        this.tronService = tronService;
    }

    @PostMapping("/start")
    public ApiGameResponse<TronGameState> start(
            @RequestParam Long userId,
            @RequestParam(required = false, defaultValue = "VS_AI") String gameMode
    ) {
        return tronService.startGame(userId, gameMode);
    }

    @PostMapping("/finish")
    public ApiGameResponse<TronGameState> finish(@RequestBody TronFinishRequest request) {
        return tronService.finishGame(request);
    }
}
