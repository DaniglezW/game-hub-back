package com.game.core.game.blackjack.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlackjackActionRequest {

    private Long sessionId;

    private BlackjackActionType action;

}
