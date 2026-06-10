package com.game.core.game.blackjack.controller;

import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.blackjack.dto.BlackjackActionRequest;
import com.game.core.game.blackjack.dto.BlackjackGameState;
import com.game.core.game.blackjack.service.BlackjackService;
import org.springframework.web.bind.annotation.*;

import static com.game.core.common.util.Constants.API_BLACKJACK;

@RestController
@RequestMapping(API_BLACKJACK)
public class BlackjackController {

    private final BlackjackService blackjackService;

    public BlackjackController(BlackjackService blackjackService) {
        this.blackjackService = blackjackService;
    }

    @PostMapping("/start")
    public ApiGameResponse<BlackjackGameState> start(
            @RequestParam Long userId,
            @RequestParam int bet
    ) {
        return blackjackService.startGame(userId, bet);
    }

    @PostMapping("/play")
    public ApiGameResponse<BlackjackGameState> play(
            @RequestBody BlackjackActionRequest request
    ) {
        return blackjackService.play(request);
    }

}

