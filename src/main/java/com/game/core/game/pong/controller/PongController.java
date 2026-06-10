package com.game.core.game.pong.controller;

import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.pong.dto.PongFinishRequest;
import com.game.core.game.pong.dto.PongGameState;
import com.game.core.game.pong.service.PongService;
import org.springframework.web.bind.annotation.*;

import static com.game.core.common.util.Constants.API_PONG;

@RestController
@RequestMapping(API_PONG)
public class PongController {

    private final PongService pongService;

    public PongController(PongService pongService) {
        this.pongService = pongService;
    }

    @PostMapping("/start")
    public ApiGameResponse<PongGameState> start(
            @RequestParam Long userId,
            @RequestParam(required = false, defaultValue = "VS_AI") String gameMode
    ) {
        return pongService.startGame(userId, gameMode);
    }

    @PostMapping("/finish")
    public ApiGameResponse<PongGameState> finish(@RequestBody PongFinishRequest request) {
        return pongService.finishGame(request);
    }
}
