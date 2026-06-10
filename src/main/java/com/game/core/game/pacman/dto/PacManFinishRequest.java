package com.game.core.game.pacman.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PacManFinishRequest {

    private Long sessionId;
    private int score;
    private int level;
    private int dotsEaten;
    private String reason;

}
