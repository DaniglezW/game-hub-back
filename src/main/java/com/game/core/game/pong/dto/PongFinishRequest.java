package com.game.core.game.pong.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PongFinishRequest {

    private Long sessionId;
    private int score;
    private int opponentScore;
    private String gameMode;
    private String reason;

}
