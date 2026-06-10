package com.game.core.game.blackjack.dto;

import lombok.*;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlackjackGameState {

    private List<HandState> playerHands;
    private HandState dealerHand;

    private Set<BlackjackActionType> availableActions;

    private Long sessionId;
    private int currentHandIndex;
    private int bet;
    private int totalWagered;
    private List<CardState> deckCards;
    private boolean finished;

    private boolean playerWon;
    private boolean playerLost;
    /** Ganancia/pérdida neta (positivo = beneficio). */
    private int amountWonOrLost;
    /** Fichas devueltas al jugador al terminar (apuesta + premio). */
    private int totalReturn;
    private String endReason;

}
