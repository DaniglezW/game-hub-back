package com.game.core.game.snake.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SnakeGameState {

    private Long sessionId;
    private int score;
    private int length;
    private int highScore;
    private boolean finished;
    private String endReason;

}
