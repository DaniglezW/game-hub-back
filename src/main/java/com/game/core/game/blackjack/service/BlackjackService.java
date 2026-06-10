package com.game.core.game.blackjack.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.blackjack.dto.BlackjackActionRequest;
import com.game.core.game.blackjack.dto.BlackjackErrorCode;
import com.game.core.game.blackjack.dto.BlackjackGameState;
import com.game.core.game.blackjack.logic.BlackjackGame;
import com.game.core.game.session.entity.Game;
import com.game.core.game.session.entity.GameSession;
import com.game.core.game.session.repository.GameSessionRepository;
import com.game.core.user.entity.User;
import com.game.core.user.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BlackjackService {

    private final GameSessionRepository gameSessionRepository;
    private final ObjectMapper objectMapper;
    private final UsersRepository usersRepository;

    public ApiGameResponse<BlackjackGameState> startGame(Long userId, int bet) {
        if (bet <= 0) {
            return ApiGameResponse.<BlackjackGameState>builder()
                    .success(false)
                    .errorCode(BlackjackErrorCode.INVALID_BET.name())
                    .message("La apuesta debe ser mayor que 0")
                    .build();
        }

        Optional<User> user = usersRepository.findById(userId);

        if (user.isEmpty()) {
            return ApiGameResponse.<BlackjackGameState>builder()
                    .success(false)
                    .errorCode(BlackjackErrorCode.USER_NOT_FOUND.name())
                    .message("Usuario no encontrado")
                    .build();
        }

        BlackjackGame game = BlackjackGame.newGame(bet);

        GameSession session = GameSession.builder()
                .user(user.get())
                .balance(bet)
                .gameType(Game.BLACKJACK)
                .startedAt(Instant.now())
                .state(writeState(game.toInternalState()))
                .build();

        session = gameSessionRepository.save(session);
        game.setSessionId(session.getId());

        BlackjackGameState publicState = game.toPublicState();
        publicState.setSessionId(session.getId());

        return ApiGameResponse.<BlackjackGameState>builder()
                .success(true)
                .message("Partida iniciada")
                .data(publicState)
                .build();
    }

    public ApiGameResponse<BlackjackGameState> play(BlackjackActionRequest request) {
        try {
            GameSession session = gameSessionRepository.findById(request.getSessionId())
                    .orElse(null);

            if (session == null) {
                return ApiGameResponse.<BlackjackGameState>builder()
                        .success(false)
                        .errorCode(BlackjackErrorCode.SESSION_NOT_FOUND.name())
                        .message("Sesión no encontrada")
                        .build();
            }

            BlackjackGameState state = readState(session.getState());
            BlackjackGame game = BlackjackGame.fromState(state);

            if (game.isFinished()) {
                BlackjackGameState finishedState = game.toPublicState();
                finishedState.setSessionId(session.getId());
                return ApiGameResponse.<BlackjackGameState>builder()
                        .success(false)
                        .errorCode(BlackjackErrorCode.GAME_FINISHED.name())
                        .message("La partida ya ha finalizado")
                        .data(finishedState)
                        .build();
            }

            if (!game.getAvailableActions().contains(request.getAction())) {
                BlackjackGameState invalidState = game.toPublicState();
                invalidState.setSessionId(session.getId());
                return ApiGameResponse.<BlackjackGameState>builder()
                        .success(false)
                        .errorCode(BlackjackErrorCode.INVALID_ACTION.name())
                        .message("La acción " + request.getAction() + " no está disponible en este momento")
                        .data(invalidState)
                        .build();
            }

            switch (request.getAction()) {
                case HIT -> game.hit();
                case STAND -> game.stand();
                case DOUBLE -> game.doubleDown();
                case SPLIT -> game.split();
            }

            BlackjackGameState newState = game.toPublicState();
            session.setState(writeState(game.toInternalState()));
            newState.setSessionId(session.getId());

            if (newState.isFinished()) {
                session.setEndedAt(Instant.now());
            }
            gameSessionRepository.save(session);

            return ApiGameResponse.<BlackjackGameState>builder()
                    .success(true)
                    .message("Movimiento realizado correctamente")
                    .data(newState)
                    .build();

        } catch (Exception e) {
            log.error("Error processing blackjack action", e);
            return ApiGameResponse.<BlackjackGameState>builder()
                    .success(false)
                    .errorCode(BlackjackErrorCode.INTERNAL_ERROR.name())
                    .message("Error interno del servidor")
                    .build();
        }
    }

    private String writeState(BlackjackGameState state) {
        try {
            return objectMapper.writeValueAsString(state);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private BlackjackGameState readState(String json) {
        try {
            return objectMapper.readValue(json, BlackjackGameState.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
