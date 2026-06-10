package com.game.core.game.tanks.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TankFinishRequest {

    private Long sessionId;
    private int score;
    private int opponentScore;
    private String gameMode;
    private String reason;

}
