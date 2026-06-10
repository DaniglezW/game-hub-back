package com.game.core.game.blackjack.logic;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.game.core.game.blackjack.dto.BlackjackGameState;
import com.game.core.game.blackjack.dto.Rank;
import com.game.core.game.blackjack.dto.Suit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlackjackGamePayoutTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void doubleDownDoublesHandBetAndTotalWagered() {
        BlackjackGame game = BlackjackGame.newGame(100);
        assertEquals(100, game.getTotalWagered());

        game.doubleDown();

        assertEquals(200, game.getPlayerHands().get(0).getBet());
        assertEquals(200, game.getTotalWagered());
    }

    @Test
    void doubledBetSurvivesSerializationRoundtrip() throws Exception {
        BlackjackGame game = BlackjackGame.newGame(100);
        game.doubleDown();

        BlackjackGameState internal = game.toInternalState();
        String json = objectMapper.writeValueAsString(internal);
        BlackjackGameState read = objectMapper.readValue(json, BlackjackGameState.class);
        BlackjackGame reloaded = BlackjackGame.fromState(read);

        assertEquals(200, reloaded.getTotalWagered());
        assertEquals(200, reloaded.getPlayerHands().get(0).getBet());
    }

    @Test
    void winAfterDoublePaysTotalReturnOf400() {
        BlackjackGame game = BlackjackGame.newGame(100);
        Hand player = game.getPlayerHands().get(0);
        Hand dealer = game.getDealerHand();

        player.getCards().clear();
        dealer.getCards().clear();

        player.add(new Card(Rank.TEN, Suit.SPADES, false));
        player.add(new Card(Rank.FIVE, Suit.HEARTS, false));
        player.add(new Card(Rank.FIVE, Suit.CLUBS, false));
        player.setBet(200);

        dealer.add(new Card(Rank.NINE, Suit.DIAMONDS, false));
        dealer.add(new Card(Rank.EIGHT, Suit.HEARTS, false));

        game.setFinished(true);
        game.setEndReason("test");

        BlackjackGameState state = game.toPublicState();

        assertEquals(200, state.getTotalWagered());
        assertEquals(200, state.getAmountWonOrLost());
        assertEquals(400, state.getTotalReturn());
        assertEquals(400, state.getTotalWagered() + state.getAmountWonOrLost());
        assertTrue(state.isPlayerWon());
    }
}
