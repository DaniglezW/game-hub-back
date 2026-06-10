package com.game.core.game.asteroids.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsteroidsFinishRequest {

    private Long sessionId;
    private int score;
    private int wave;
    private int asteroidsDestroyed;
    private String reason;

}
