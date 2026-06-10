package com.game.core.game.skyjump.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkyJumpFinishRequest {

    private Long sessionId;
    private int score;
    private int maxHeight;
    private int platformsJumped;
    private String reason;

}
