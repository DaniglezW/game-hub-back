package com.game.core.game.snake.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.session.entity.Game;
import com.game.core.game.session.entity.GameResult;
import com.game.core.game.session.entity.GameSession;
import com.game.core.game.session.repository.GameSessionRepository;
import com.game.core.game.snake.dto.SnakeErrorCode;
import com.game.core.game.snake.dto.SnakeFinishRequest;
import com.game.core.game.snake.dto.SnakeGameState;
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
public class SnakeService {

    private final GameSessionRepository gameSessionRepository;
    private final UsersRepository usersRepository;
    private final ObjectMapper objectMapper;

    public ApiGameResponse<SnakeGameState> startGame(Long userId) {
        try {
            if (userId == null) {
                return ApiGameResponse.<SnakeGameState>builder()
                        .success(false)
                        .errorCode(SnakeErrorCode.USER_NOT_FOUND.name())
                        .message("Usuario no valido")
                        .build();
            }

            var user = usersRepository.findById(userId);
            if (user.isEmpty()) {
                return ApiGameResponse.<SnakeGameState>builder()
                        .success(false)
                        .errorCode(SnakeErrorCode.USER_NOT_FOUND.name())
                        .message("Usuario no encontrado")
                        .build();
            }

            int highScore = gameSessionRepository.findHighScoreByUserAndGameType(userId, Game.SNAKE);

            SnakeGameState state = SnakeGameState.builder()
                    .score(0)
                    .length(3)
                    .highScore(highScore)
                    .finished(false)
                    .build();

            GameSession session = GameSession.builder()
                    .user(user.get())
                    .balance(0)
                    .gameType(Game.SNAKE)
                    .score(0)
                    .startedAt(Instant.now())
                    .state(writeState(state))
                    .build();

            session = gameSessionRepository.save(session);
            state.setSessionId(session.getId());

            return ApiGameResponse.<SnakeGameState>builder()
                    .success(true)
                    .message("Partida de Snake iniciada")
                    .data(state)
                    .build();

        } catch (Exception e) {
            log.error("Error starting snake game for userId={}", userId, e);
            return ApiGameResponse.<SnakeGameState>builder()
                    .success(false)
                    .errorCode(SnakeErrorCode.INTERNAL_ERROR.name())
                    .message("Error interno del servidor")
                    .build();
        }
    }

    public ApiGameResponse<SnakeGameState> finishGame(SnakeFinishRequest request) {
        try {
            if (request == null || request.getSessionId() == null) {
                return ApiGameResponse.<SnakeGameState>builder()
                        .success(false)
                        .errorCode(SnakeErrorCode.SESSION_NOT_FOUND.name())
                        .message("Sesion no valida")
                        .build();
            }

            GameSession session = gameSessionRepository.findById(request.getSessionId()).orElse(null);

            if (session == null) {
                return ApiGameResponse.<SnakeGameState>builder()
                        .success(false)
                        .errorCode(SnakeErrorCode.SESSION_NOT_FOUND.name())
                        .message("Sesion no encontrada")
                        .build();
            }

            if (session.getGameType() != Game.SNAKE) {
                return ApiGameResponse.<SnakeGameState>builder()
                        .success(false)
                        .errorCode(SnakeErrorCode.SESSION_NOT_FOUND.name())
                        .message("La sesion no pertenece a Snake")
                        .build();
            }

            if (session.getEndedAt() != null) {
                SnakeGameState finished = readState(session.getState());
                finished.setSessionId(session.getId());
                return ApiGameResponse.<SnakeGameState>builder()
                        .success(false)
                        .errorCode(SnakeErrorCode.GAME_FINISHED.name())
                        .message("La partida ya ha finalizado")
                        .data(finished)
                        .build();
            }

            if (request.getScore() < 0) {
                return ApiGameResponse.<SnakeGameState>builder()
                        .success(false)
                        .errorCode(SnakeErrorCode.INVALID_SCORE.name())
                        .message("Puntuacion invalida")
                        .build();
            }

            SnakeGameState state = readState(session.getState());
            state.setScore(request.getScore());
            state.setLength(Math.max(3, request.getLength()));
            state.setFinished(true);
            state.setEndReason(request.getReason() != null ? request.getReason() : "GAME_OVER");
            state.setSessionId(session.getId());

            int highScore = Math.max(state.getHighScore(), request.getScore());
            state.setHighScore(highScore);

            session.setScore(request.getScore());
            session.setResult(request.getScore() > 0 ? GameResult.WIN : GameResult.LOSE);
            session.setEndedAt(Instant.now());
            session.setState(writeState(state));
            session.setGameData(String.format(
                    "{\"length\":%d,\"foodEaten\":%d}",
                    Math.max(3, request.getLength()),
                    Math.max(0, request.getFoodEaten())
            ));
            gameSessionRepository.save(session);

            return ApiGameResponse.<SnakeGameState>builder()
                    .success(true)
                    .message("Partida guardada")
                    .data(state)
                    .build();

        } catch (Exception e) {
            log.error("Error finishing snake game sessionId={}", request != null ? request.getSessionId() : null, e);
            return ApiGameResponse.<SnakeGameState>builder()
                    .success(false)
                    .errorCode(SnakeErrorCode.INTERNAL_ERROR.name())
                    .message("Error interno del servidor")
                    .build();
        }
    }

    private String writeState(SnakeGameState state) {
        try {
            return objectMapper.writeValueAsString(state);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private SnakeGameState readState(String json) {
        try {
            if (json == null || json.isBlank()) {
                return SnakeGameState.builder()
                        .score(0)
                        .length(3)
                        .highScore(0)
                        .finished(false)
                        .build();
            }
            return objectMapper.readValue(json, SnakeGameState.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
