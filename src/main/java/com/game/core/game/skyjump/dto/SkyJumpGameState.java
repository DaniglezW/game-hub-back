package com.game.core.game.skyjump.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkyJumpGameState {

    private Long sessionId;
    private int score;
    private int maxHeight;
    private int highScore;
    private boolean finished;
    private String endReason;

}
