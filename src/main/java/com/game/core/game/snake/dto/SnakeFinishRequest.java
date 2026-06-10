package com.game.core.game.snake.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SnakeFinishRequest {

    private Long sessionId;
    private int score;
    private int length;
    private int foodEaten;
    private String reason;

}
