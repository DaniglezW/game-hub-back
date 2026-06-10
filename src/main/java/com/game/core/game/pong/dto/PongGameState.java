package com.game.core.game.pong.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PongGameState {

    private Long sessionId;
    private int score;
    private int opponentScore;
    private int winTarget;
    private int highScore;
    private boolean finished;
    private String endReason;
    private String gameMode;

}
