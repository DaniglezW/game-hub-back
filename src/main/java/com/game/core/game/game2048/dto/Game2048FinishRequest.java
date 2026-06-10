package com.game.core.game.game2048.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Game2048FinishRequest {

    private Long sessionId;
    private int score;
    private int bestTile;
    private int moves;
    private String reason;

}
