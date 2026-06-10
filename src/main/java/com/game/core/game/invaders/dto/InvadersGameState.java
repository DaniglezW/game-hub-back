package com.game.core.game.invaders.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvadersGameState {

    private Long sessionId;
    private int score;
    private int wave;
    private int lives;
    private int highScore;
    private boolean finished;
    private String endReason;

}
