package com.game.core.game.tanks.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TankGameState {

    private Long sessionId;
    private int score;
    private int opponentScore;
    private int winTarget;
    private int highScore;
    private boolean finished;
    private String endReason;
    private String gameMode;

}
