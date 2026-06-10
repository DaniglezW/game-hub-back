package com.game.core.game.game2048.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Game2048GameState {

    private Long sessionId;
    private int score;
    private int bestTile;
    private int highScore;
    private boolean finished;
    private String endReason;

}
