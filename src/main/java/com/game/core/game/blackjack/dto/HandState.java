package com.game.core.game.blackjack.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HandState {

    private List<CardState> cards;
    private int score;
    private boolean blackjack;
    private boolean bust;
    private boolean active;
    private int bet;
    private String result;

}

