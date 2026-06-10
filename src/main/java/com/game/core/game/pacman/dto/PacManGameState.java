package com.game.core.game.pacman.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PacManGameState {

    private Long sessionId;
    private int score;
    private int level;
    private int lives;
    private int highScore;
    private boolean finished;
    private String endReason;

}
