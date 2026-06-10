package com.game.core.game.blackjack.logic;

import com.game.core.game.blackjack.dto.CardState;
import com.game.core.game.blackjack.dto.HandState;
import com.game.core.game.blackjack.dto.Rank;
import com.game.core.game.blackjack.dto.Suit;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public class Hand {

    private final List<Card> cards = new ArrayList<>();
    @Getter
    @Setter
    private int bet = 0;

    public void add(Card card) {
        cards.add(card);
    }

    public List<Card> getCards() {
        return cards;
    }

    public int getScore() {
        int score = 0;
        int aces = 0;

        for (Card card : cards) {
            score += card.getValue();
            if (card.getRank() == Rank.ACE) {
                aces++;
            }
        }

        // Ajustar As de 11 → 1 si nos pasamos
        while (score > 21 && aces > 0) {
            score -= 10;
            aces--;
        }

        return score;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && getScore() == 21;
    }

    public boolean isBust() {
        return getScore() > 21;
    }

    public boolean canSplit() {
        return cards.size() == 2 &&
                cards.get(0).getRank() == cards.get(1).getRank();
    }

    public HandState toState(boolean hideScore, boolean active, String result) {
        return HandState.builder()
                .cards(
                        cards.stream()
                                .map(card -> CardState.builder()
                                        .rank(card.isHidden() ? null : card.getRank().name())
                                        .suit(card.isHidden() ? null : card.getSuit().name())
                                        .build()
                                )
                                .toList()
                )
                .score(hideScore ? getVisibleScore() : getScore())
                .blackjack(!hideScore && isBlackjack())
                .bust(!hideScore && isBust())
                .active(active)
                .bet(bet)
                .result(result)
                .build();
    }

    public Hand copy() {
        Hand copy = new Hand();
        for (Card card : this.cards) {
            copy.add(new Card(card.getRank(), card.getSuit(), card.isHidden()));
        }
        copy.setBet(this.bet);
        return copy;
    }

    public static Hand fromState(HandState state) {
        Hand hand = new Hand();
        state.getCards().forEach(cardState ->
                hand.add(new Card(
                        Rank.valueOf(cardState.getRank()),
                        Suit.valueOf(cardState.getSuit()),
                        false
                ))
        );
        hand.setBet(state.getBet());
        return hand;
    }

    public int getVisibleScore() {
        int score = 0;
        int aces = 0;

        for (Card card : cards) {
            if (card.isHidden()) continue;

            score += card.getValue();
            if (card.getRank() == Rank.ACE) {
                aces++;
            }
        }

        while (score > 21 && aces > 0) {
            score -= 10;
            aces--;
        }

        return score;
    }

    public HandState toFullState() {
        return HandState.builder()
                .cards(cards.stream()
                        .map(c -> CardState.builder()
                                .rank(c.getRank().name())
                                .suit(c.getSuit().name())
                                .build())
                        .toList())
                .score(getScore())
                .blackjack(isBlackjack())
                .bust(isBust())
                .bet(bet)
                .build();
    }

}
