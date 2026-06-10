package com.game.core.game.invaders.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvadersFinishRequest {

    private Long sessionId;
    private int score;
    private int wave;
    private int invadersDestroyed;
    private String reason;

}
