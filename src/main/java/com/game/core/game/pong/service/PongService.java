package com.game.core.game.pong.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.pong.dto.PongErrorCode;
import com.game.core.game.pong.dto.PongFinishRequest;
import com.game.core.game.pong.dto.PongGameState;
import com.game.core.game.session.entity.Game;
import com.game.core.game.session.entity.GameResult;
import com.game.core.game.session.entity.GameSession;
import com.game.core.game.session.repository.GameSessionRepository;
import com.game.core.user.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PongService {

    private static final int WIN_TARGET = 7;

    private final GameSessionRepository gameSessionRepository;
    private final UsersRepository usersRepository;
    private final ObjectMapper objectMapper;

    public ApiGameResponse<PongGameState> startGame(Long userId, String gameMode) {
        try {
            if (userId == null) {
                return ApiGameResponse.<PongGameState>builder()
                        .success(false)
                        .errorCode(PongErrorCode.USER_NOT_FOUND.name())
                        .message("Usuario no valido")
                        .build();
            }

            var user = usersRepository.findById(userId);
            if (user.isEmpty()) {
                return ApiGameResponse.<PongGameState>builder()
                        .success(false)
                        .errorCode(PongErrorCode.USER_NOT_FOUND.name())
                        .message("Usuario no encontrado")
                        .build();
            }

            String mode = normalizeMode(gameMode);
            int highScore = gameSessionRepository.findHighScoreByUserAndGameType(userId, Game.PONG);

            PongGameState state = PongGameState.builder()
                    .score(0)
                    .opponentScore(0)
                    .winTarget(WIN_TARGET)
                    .highScore(highScore)
                    .finished(false)
                    .gameMode(mode)
                    .build();

            GameSession session = GameSession.builder()
                    .user(user.get())
                    .balance(0)
                    .gameType(Game.PONG)
                    .score(0)
                    .startedAt(Instant.now())
                    .state(writeState(state))
                    .build();

            session = gameSessionRepository.save(session);
            state.setSessionId(session.getId());

            return ApiGameResponse.<PongGameState>builder()
                    .success(true)
                    .message("Partida de Pong iniciada")
                    .data(state)
                    .build();

        } catch (Exception e) {
            log.error("Error starting pong game for userId={}", userId, e);
            return ApiGameResponse.<PongGameState>builder()
                    .success(false)
                    .errorCode(PongErrorCode.INTERNAL_ERROR.name())
                    .message("Error interno del servidor")
                    .build();
        }
    }

    public ApiGameResponse<PongGameState> finishGame(PongFinishRequest request) {
        try {
            if (request == null || request.getSessionId() == null) {
                return ApiGameResponse.<PongGameState>builder()
                        .success(false)
                        .errorCode(PongErrorCode.SESSION_NOT_FOUND.name())
                        .message("Sesion no valida")
                        .build();
            }

            GameSession session = gameSessionRepository.findById(request.getSessionId())
                    .orElse(null);

            if (session == null) {
                return ApiGameResponse.<PongGameState>builder()
                        .success(false)
                        .errorCode(PongErrorCode.SESSION_NOT_FOUND.name())
                        .message("Sesion no encontrada")
                        .build();
            }

            if (session.getGameType() != Game.PONG) {
                return ApiGameResponse.<PongGameState>builder()
                        .success(false)
                        .errorCode(PongErrorCode.SESSION_NOT_FOUND.name())
                        .message("La sesion no pertenece a Pong")
                        .build();
            }

            if (session.getEndedAt() != null) {
                PongGameState finished = readState(session.getState());
                finished.setSessionId(session.getId());
                return ApiGameResponse.<PongGameState>builder()
                        .success(false)
                        .errorCode(PongErrorCode.GAME_FINISHED.name())
                        .message("La partida ya ha finalizado")
                        .data(finished)
                        .build();
            }

            if (request.getScore() < 0 || request.getOpponentScore() < 0) {
                return ApiGameResponse.<PongGameState>builder()
                        .success(false)
                        .errorCode(PongErrorCode.INVALID_SCORE.name())
                        .message("Puntuacion invalida")
                        .build();
            }

            PongGameState state = readState(session.getState());
            state.setScore(request.getScore());
            state.setOpponentScore(request.getOpponentScore());
            state.setFinished(true);
            state.setEndReason(request.getReason() != null ? request.getReason() : "GAME_OVER");
            state.setGameMode(normalizeMode(request.getGameMode() != null ? request.getGameMode() : state.getGameMode()));
            state.setSessionId(session.getId());

            int playerScore = Math.max(request.getScore(), 0);
            int highScore = Math.max(state.getHighScore(), playerScore);
            state.setHighScore(highScore);

            boolean playerWon = playerScore > request.getOpponentScore();
            session.setScore(playerScore);
            session.setResult(playerWon ? GameResult.WIN : GameResult.LOSE);
            session.setEndedAt(Instant.now());
            session.setState(writeState(state));
            session.setGameData(String.format(
                    "{\"opponentScore\":%d,\"gameMode\":\"%s\"}",
                    Math.max(0, request.getOpponentScore()),
                    state.getGameMode()
            ));
            gameSessionRepository.save(session);

            return ApiGameResponse.<PongGameState>builder()
                    .success(true)
                    .message("Partida guardada")
                    .data(state)
                    .build();

        } catch (Exception e) {
            log.error("Error finishing pong game sessionId={}", request != null ? request.getSessionId() : null, e);
            return ApiGameResponse.<PongGameState>builder()
                    .success(false)
                    .errorCode(PongErrorCode.INTERNAL_ERROR.name())
                    .message("Error interno del servidor")
                    .build();
        }
    }

    private String normalizeMode(String gameMode) {
        if (gameMode != null && gameMode.equalsIgnoreCase("TWO_PLAYER")) {
            return "TWO_PLAYER";
        }
        return "VS_AI";
    }

    private String writeState(PongGameState state) {
        try {
            return objectMapper.writeValueAsString(state);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private PongGameState readState(String json) {
        try {
            if (json == null || json.isBlank()) {
                return PongGameState.builder()
                        .score(0)
                        .opponentScore(0)
                        .winTarget(WIN_TARGET)
                        .highScore(0)
                        .finished(false)
                        .gameMode("VS_AI")
                        .build();
            }
            return objectMapper.readValue(json, PongGameState.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
