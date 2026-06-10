package com.game.core.game.blackjack.logic;

import com.game.core.game.blackjack.dto.Rank;
import com.game.core.game.blackjack.dto.Suit;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Card {

    private Rank rank;
    private Suit suit;
    private boolean hidden = false;

    public int getValue() {
        return switch (rank) {
            case TWO -> 2;
            case THREE -> 3;
            case FOUR -> 4;
            case FIVE -> 5;
            case SIX -> 6;
            case SEVEN -> 7;
            case EIGHT -> 8;
            case NINE -> 9;
            case TEN, JACK, QUEEN, KING -> 10;
            case ACE -> 11; // el ajuste se hace en la mano
        };
    }

}
