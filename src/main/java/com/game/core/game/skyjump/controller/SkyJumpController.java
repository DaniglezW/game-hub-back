package com.game.core.game.skyjump.controller;

import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.skyjump.dto.SkyJumpFinishRequest;
import com.game.core.game.skyjump.dto.SkyJumpGameState;
import com.game.core.game.skyjump.service.SkyJumpService;
import org.springframework.web.bind.annotation.*;

import static com.game.core.common.util.Constants.API_SKYJUMP;

@RestController
@RequestMapping(API_SKYJUMP)
public class SkyJumpController {

    private final SkyJumpService skyJumpService;

    public SkyJumpController(SkyJumpService skyJumpService) {
        this.skyJumpService = skyJumpService;
    }

    @PostMapping("/start")
    public ApiGameResponse<SkyJumpGameState> start(@RequestParam Long userId) {
        return skyJumpService.startGame(userId);
    }

    @PostMapping("/finish")
    public ApiGameResponse<SkyJumpGameState> finish(@RequestBody SkyJumpFinishRequest request) {
        return skyJumpService.finishGame(request);
    }
}
