package com.game.core.game.asteroids.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.asteroids.dto.AsteroidsErrorCode;
import com.game.core.game.asteroids.dto.AsteroidsFinishRequest;
import com.game.core.game.asteroids.dto.AsteroidsGameState;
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
public class AsteroidsService {

    private static final int STARTING_LIVES = 3;

    private final GameSessionRepository gameSessionRepository;
    private final UsersRepository usersRepository;
    private final ObjectMapper objectMapper;

    public ApiGameResponse<AsteroidsGameState> startGame(Long userId) {
        try {
            if (userId == null) {
                return ApiGameResponse.<AsteroidsGameState>builder()
                        .success(false)
                        .errorCode(AsteroidsErrorCode.USER_NOT_FOUND.name())
                        .message("Usuario no valido")
                        .build();
            }

            var user = usersRepository.findById(userId);
            if (user.isEmpty()) {
                return ApiGameResponse.<AsteroidsGameState>builder()
                        .success(false)
                        .errorCode(AsteroidsErrorCode.USER_NOT_FOUND.name())
                        .message("Usuario no encontrado")
                        .build();
            }

            int highScore = gameSessionRepository.findHighScoreByUserAndGameType(userId, Game.ASTEROIDS);

            AsteroidsGameState state = AsteroidsGameState.builder()
                    .score(0)
                    .wave(1)
                    .lives(STARTING_LIVES)
                    .highScore(highScore)
                    .finished(false)
                    .build();

            GameSession session = GameSession.builder()
                    .user(user.get())
                    .balance(0)
                    .gameType(Game.ASTEROIDS)
                    .score(0)
                    .startedAt(Instant.now())
                    .state(writeState(state))
                    .build();

            session = gameSessionRepository.save(session);
            state.setSessionId(session.getId());

            return ApiGameResponse.<AsteroidsGameState>builder()
                    .success(true)
                    .message("Partida de Asteroids iniciada")
                    .data(state)
                    .build();

        } catch (Exception e) {
            log.error("Error starting asteroids game for userId={}", userId, e);
            return ApiGameResponse.<AsteroidsGameState>builder()
                    .success(false)
                    .errorCode(AsteroidsErrorCode.INTERNAL_ERROR.name())
                    .message("Error interno del servidor")
                    .build();
        }
    }

    public ApiGameResponse<AsteroidsGameState> finishGame(AsteroidsFinishRequest request) {
        try {
            if (request == null || request.getSessionId() == null) {
                return ApiGameResponse.<AsteroidsGameState>builder()
                        .success(false)
                        .errorCode(AsteroidsErrorCode.SESSION_NOT_FOUND.name())
                        .message("Sesion no valida")
                        .build();
            }

            GameSession session = gameSessionRepository.findById(request.getSessionId())
                    .orElse(null);

            if (session == null) {
                return ApiGameResponse.<AsteroidsGameState>builder()
                        .success(false)
                        .errorCode(AsteroidsErrorCode.SESSION_NOT_FOUND.name())
                        .message("Sesion no encontrada")
                        .build();
            }

            if (session.getGameType() != Game.ASTEROIDS) {
                return ApiGameResponse.<AsteroidsGameState>builder()
                        .success(false)
                        .errorCode(AsteroidsErrorCode.SESSION_NOT_FOUND.name())
                        .message("La sesion no pertenece a Asteroids")
                        .build();
            }

            if (session.getEndedAt() != null) {
                AsteroidsGameState finished = readState(session.getState());
                finished.setSessionId(session.getId());
                return ApiGameResponse.<AsteroidsGameState>builder()
                        .success(false)
                        .errorCode(AsteroidsErrorCode.GAME_FINISHED.name())
                        .message("La partida ya ha finalizado")
                        .data(finished)
                        .build();
            }

            if (request.getScore() < 0) {
                return ApiGameResponse.<AsteroidsGameState>builder()
                        .success(false)
                        .errorCode(AsteroidsErrorCode.INVALID_SCORE.name())
                        .message("Puntuacion invalida")
                        .build();
            }

            AsteroidsGameState state = readState(session.getState());
            state.setScore(request.getScore());
            state.setWave(Math.max(1, request.getWave()));
            state.setLives(0);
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
                    "{\"asteroidsDestroyed\":%d,\"wave\":%d}",
                    Math.max(0, request.getAsteroidsDestroyed()),
                    Math.max(1, request.getWave())
            ));
            gameSessionRepository.save(session);

            return ApiGameResponse.<AsteroidsGameState>builder()
                    .success(true)
                    .message("Partida guardada")
                    .data(state)
                    .build();

        } catch (Exception e) {
            log.error("Error finishing asteroids game sessionId={}", request != null ? request.getSessionId() : null, e);
            return ApiGameResponse.<AsteroidsGameState>builder()
                    .success(false)
                    .errorCode(AsteroidsErrorCode.INTERNAL_ERROR.name())
                    .message("Error interno del servidor")
                    .build();
        }
    }

    private String writeState(AsteroidsGameState state) {
        try {
            return objectMapper.writeValueAsString(state);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private AsteroidsGameState readState(String json) {
        try {
            if (json == null || json.isBlank()) {
                return AsteroidsGameState.builder()
                        .score(0)
                        .wave(1)
                        .lives(0)
                        .highScore(0)
                        .finished(false)
                        .build();
            }
            return objectMapper.readValue(json, AsteroidsGameState.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
