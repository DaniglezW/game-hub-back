package com.game.core.game.tron.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TronFinishRequest {

    private Long sessionId;
    private int score;
    private int opponentScore;
    private String gameMode;
    private String reason;

}
