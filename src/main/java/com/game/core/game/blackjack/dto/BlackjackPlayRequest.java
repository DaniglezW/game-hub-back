package com.game.core.game.blackjack.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BlackjackPlayRequest {

    private BlackjackActionType action;
    private BlackjackGameState state;

}

