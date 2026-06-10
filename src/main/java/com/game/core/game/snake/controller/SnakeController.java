package com.game.core.game.snake.controller;

import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.snake.dto.SnakeFinishRequest;
import com.game.core.game.snake.dto.SnakeGameState;
import com.game.core.game.snake.service.SnakeService;
import org.springframework.web.bind.annotation.*;

import static com.game.core.common.util.Constants.API_SNAKE;

@RestController
@RequestMapping(API_SNAKE)
public class SnakeController {

    private final SnakeService snakeService;

    public SnakeController(SnakeService snakeService) {
        this.snakeService = snakeService;
    }

    @PostMapping("/start")
    public ApiGameResponse<SnakeGameState> start(@RequestParam Long userId) {
        return snakeService.startGame(userId);
    }

    @PostMapping("/finish")
    public ApiGameResponse<SnakeGameState> finish(@RequestBody SnakeFinishRequest request) {
        return snakeService.finishGame(request);
    }
}
