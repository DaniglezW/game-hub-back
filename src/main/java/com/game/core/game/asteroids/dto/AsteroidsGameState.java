package com.game.core.game.asteroids.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsteroidsGameState {

    private Long sessionId;
    private int score;
    private int wave;
    private int lives;
    private int highScore;
    private boolean finished;
    private String endReason;

}
