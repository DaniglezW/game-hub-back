package com.game.core.game.blackjack.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardState {

    private String rank;
    private String suit;

}
