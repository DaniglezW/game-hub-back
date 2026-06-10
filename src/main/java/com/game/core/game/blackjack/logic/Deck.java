package com.game.core.game.blackjack.logic;

import com.game.core.game.blackjack.dto.CardState;
import com.game.core.game.blackjack.dto.Rank;
import com.game.core.game.blackjack.dto.Suit;

import java.util.*;

public class Deck {

    private static final int NUMBER_OF_DECKS = 6;
    private static final int RESHUFFLE_THRESHOLD = 60;

    private final Deque<Card> cards = new ArrayDeque<>();

    public Deck() {
        shuffleNewDeck();
    }

    private Deck(boolean skipShuffle) {
        if (!skipShuffle) {
            shuffleNewDeck();
        }
    }

    public Card draw() {
        if (cards.size() <= RESHUFFLE_THRESHOLD) {
            shuffleNewDeck();
        }
        return cards.poll();
    }

    public List<CardState> toState() {
        List<CardState> states = new ArrayList<>();
        for (Card card : cards) {
            states.add(CardState.builder()
                    .rank(card.getRank().name())
                    .suit(card.getSuit().name())
                    .build());
        }
        return states;
    }

    public static Deck fromState(List<CardState> states) {
        Deck deck = new Deck(true);
        if (states != null) {
            for (CardState state : states) {
                deck.cards.addLast(new Card(
                        Rank.valueOf(state.getRank()),
                        Suit.valueOf(state.getSuit()),
                        false
                ));
            }
        }
        if (deck.cards.isEmpty()) {
            deck.shuffleNewDeck();
        }
        return deck;
    }

    private void shuffleNewDeck() {
        List<Card> temp = new ArrayList<>();

        for (int d = 0; d < NUMBER_OF_DECKS; d++) {
            for (Suit suit : Suit.values()) {
                for (Rank rank : Rank.values()) {
                    temp.add(new Card(rank, suit, false));
                }
            }
        }

        Collections.shuffle(temp);
        cards.clear();
        cards.addAll(temp);
    }

}
