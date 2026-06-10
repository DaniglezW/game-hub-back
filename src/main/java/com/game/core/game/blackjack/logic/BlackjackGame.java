package com.game.core.game.blackjack.logic;

import com.game.core.game.blackjack.dto.BlackjackActionType;
import com.game.core.game.blackjack.dto.BlackjackGameState;
import lombok.*;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlackjackGame {

    private Deck deck;
    private List<Hand> playerHands;
    private Hand dealerHand;

    private Long sessionId;
    private int currentHandIndex;
    private int bet;
    private boolean finished;

    private boolean playerWon;
    private boolean playerLost;
    private int amountWonOrLost;
    private String endReason;

    public static BlackjackGame newGame(int bet) {
        BlackjackGame game = new BlackjackGame();
        game.deck = new Deck();
        game.playerHands = new ArrayList<>();
        game.dealerHand = new Hand();
        game.currentHandIndex = 0;
        game.bet = bet;
        game.finished = false;

        Hand playerHand = new Hand();
        playerHand.add(game.deck.draw());
        playerHand.add(game.deck.draw());
        playerHand.setBet(bet);

        game.dealerHand.add(game.deck.draw());
        game.dealerHand.add(game.deck.draw());

        game.playerHands.add(playerHand);
        game.resolveInitialRound();

        return game;
    }

    public static BlackjackGame fromState(BlackjackGameState state) {
        BlackjackGame game = new BlackjackGame();
        game.deck = Deck.fromState(state.getDeckCards());
        game.playerHands = new ArrayList<>(
                state.getPlayerHands().stream()
                        .map(Hand::fromState)
                        .toList()
        );
        game.dealerHand = Hand.fromState(state.getDealerHand());
        game.currentHandIndex = state.getCurrentHandIndex();
        game.bet = state.getBet();
        game.finished = state.isFinished();
        game.sessionId = state.getSessionId();
        game.playerWon = state.isPlayerWon();
        game.playerLost = state.isPlayerLost();
        game.amountWonOrLost = state.getAmountWonOrLost();
        game.endReason = state.getEndReason();
        return game;
    }

    public BlackjackGameState toPublicState() {
        Hand dealerHandForResponse = dealerHand.copy();
        if (!finished && dealerHandForResponse.getCards().size() > 1) {
            dealerHandForResponse.getCards().get(1).setHidden(true);
        }

        int totalResult = 0;
        List<String> handResults = new ArrayList<>();
        int totalWagered = getTotalWagered();

        if (finished) {
            int dealerScore = dealerHand.getScore();
            boolean dealerBlackjack = dealerHand.isBlackjack();

            for (Hand hand : playerHands) {
                int handScore = hand.getScore();
                int handBet = hand.getBet();
                String handResult;

                if (hand.isBlackjack()) {
                    if (dealerBlackjack) {
                        handResult = "PUSH";
                        totalResult += handBet;
                    } else {
                        handResult = "WIN";
                        totalResult += (handBet * 5) / 2;
                    }
                } else if (handScore > 21) {
                    handResult = "LOSE";
                } else if (dealerBlackjack) {
                    handResult = "LOSE";
                } else if (dealerScore > 21) {
                    handResult = "WIN";
                    totalResult += handBet * 2;
                } else if (handScore > dealerScore) {
                    handResult = "WIN";
                    totalResult += handBet * 2;
                } else if (handScore < dealerScore) {
                    handResult = "LOSE";
                } else {
                    handResult = "PUSH";
                    totalResult += handBet;
                }

                handResults.add(handResult);
            }
        } else {
            for (Hand hand : playerHands) {
                handResults.add("NONE");
            }
        }

        int netResult = finished ? totalResult - totalWagered : 0;

        return BlackjackGameState.builder()
                .playerHands(
                        IntStream.range(0, playerHands.size())
                                .mapToObj(i -> playerHands.get(i)
                                        .toState(false, i == currentHandIndex, handResults.get(i)))
                                .toList()
                )
                .dealerHand(dealerHandForResponse.toState(!finished, false, "NONE"))
                .sessionId(sessionId)
                .currentHandIndex(currentHandIndex)
                .bet(bet)
                .totalWagered(totalWagered)
                .finished(finished)
                .playerWon(finished && netResult > 0)
                .playerLost(finished && netResult < 0)
                .amountWonOrLost(netResult)
                .totalReturn(finished ? totalResult : 0)
                .endReason(finished ? endReason : null)
                .availableActions(getAvailableActions())
                .build();
    }

    public void hit() {
        Hand hand = getCurrentHand();

        if (finished || hand.isBust()) return;

        hand.add(deck.draw());

        if (hand.isBust()) {
            moveToNextHandOrDealer();
        }
    }

    public void stand() {
        if (finished) return;
        moveToNextHandOrDealer();
    }

    public void doubleDown() {
        Hand hand = getCurrentHand();

        if (finished || hand.getCards().size() != 2 || hand.isBust()) return;

        hand.setBet(hand.getBet() * 2);
        hand.add(deck.draw());

        moveToNextHandOrDealer();
    }

    public void split() {
        Hand hand = getCurrentHand();

        if (finished || !hand.canSplit()) return;

        Card card1 = hand.getCards().get(0);
        Card card2 = hand.getCards().get(1);
        int handBet = hand.getBet();

        Hand hand1 = new Hand();
        hand1.add(card1);
        hand1.add(deck.draw());
        hand1.setBet(handBet);

        Hand hand2 = new Hand();
        hand2.add(card2);
        hand2.add(deck.draw());
        hand2.setBet(handBet);

        playerHands.set(currentHandIndex, hand1);
        playerHands.add(currentHandIndex + 1, hand2);
    }

    private void dealerPlay() {
        while (dealerHand.getScore() < 17) {
            dealerHand.add(deck.draw());
        }
        finished = true;
        endReason = "game finished";
    }

    private void moveToNextHandOrDealer() {
        if (currentHandIndex + 1 < playerHands.size()) {
            currentHandIndex++;
            return;
        }

        if (allPlayerHandsBust()) {
            finished = true;
            endReason = "all hands bust";
            return;
        }

        dealerPlay();
    }

    private boolean allPlayerHandsBust() {
        return playerHands.stream().allMatch(Hand::isBust);
    }

    private void resolveInitialRound() {
        Hand playerHand = playerHands.get(0);
        boolean playerBlackjack = playerHand.isBlackjack();
        boolean dealerBlackjack = dealerHand.isBlackjack();

        if (playerBlackjack || dealerBlackjack) {
            finished = true;
            endReason = playerBlackjack && dealerBlackjack
                    ? "both blackjack"
                    : playerBlackjack
                    ? "player blackjack"
                    : "dealer blackjack";
        }
    }

    public int getTotalWagered() {
        return playerHands.stream().mapToInt(Hand::getBet).sum();
    }

    public int getExtraBetForAction(BlackjackActionType action) {
        Hand hand = getCurrentHand();
        return switch (action) {
            case SPLIT, DOUBLE -> hand.getBet();
            default -> 0;
        };
    }

    public Set<BlackjackActionType> getAvailableActions() {
        Set<BlackjackActionType> actions = EnumSet.noneOf(BlackjackActionType.class);

        if (finished) {
            return actions;
        }

        Hand hand = getCurrentHand();

        if (hand.isBust()) {
            return actions;
        }

        actions.add(BlackjackActionType.HIT);
        actions.add(BlackjackActionType.STAND);

        if (hand.getCards().size() == 2) {
            int score = hand.getScore();
            if (score >= 9 && score <= 11) {
                actions.add(BlackjackActionType.DOUBLE);
            }
            if (hand.canSplit()) {
                actions.add(BlackjackActionType.SPLIT);
            }
        }

        return actions;
    }

    private Hand getCurrentHand() {
        return playerHands.get(currentHandIndex);
    }

    public BlackjackGameState toInternalState() {
        return BlackjackGameState.builder()
                .playerHands(playerHands.stream().map(Hand::toFullState).toList())
                .dealerHand(dealerHand.toFullState())
                .deckCards(deck.toState())
                .sessionId(sessionId)
                .currentHandIndex(currentHandIndex)
                .bet(bet)
                .totalWagered(getTotalWagered())
                .finished(finished)
                .playerWon(playerWon)
                .playerLost(playerLost)
                .amountWonOrLost(amountWonOrLost)
                .endReason(endReason)
                .build();
    }

}
