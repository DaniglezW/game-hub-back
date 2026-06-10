package com.game.core.game.game2048.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.game2048.dto.Game2048ErrorCode;
import com.game.core.game.game2048.dto.Game2048FinishRequest;
import com.game.core.game.game2048.dto.Game2048GameState;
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
public class Game2048Service {

    private final GameSessionRepository gameSessionRepository;
    private final UsersRepository usersRepository;
    private final ObjectMapper objectMapper;

    public ApiGameResponse<Game2048GameState> startGame(Long userId) {
        try {
            if (userId == null) {
                return ApiGameResponse.<Game2048GameState>builder()
                        .success(false)
                        .errorCode(Game2048ErrorCode.USER_NOT_FOUND.name())
                        .message("Usuario no valido")
                        .build();
            }

            var user = usersRepository.findById(userId);
            if (user.isEmpty()) {
                return ApiGameResponse.<Game2048GameState>builder()
                        .success(false)
                        .errorCode(Game2048ErrorCode.USER_NOT_FOUND.name())
                        .message("Usuario no encontrado")
                        .build();
            }

            int highScore = gameSessionRepository.findHighScoreByUserAndGameType(userId, Game.GAME2048);

            Game2048GameState state = Game2048GameState.builder()
                    .score(0)
                    .bestTile(0)
                    .highScore(highScore)
                    .finished(false)
                    .build();

            GameSession session = GameSession.builder()
                    .user(user.get())
                    .balance(0)
                    .gameType(Game.GAME2048)
                    .score(0)
                    .startedAt(Instant.now())
                    .state(writeState(state))
                    .build();

            session = gameSessionRepository.save(session);
            state.setSessionId(session.getId());

            return ApiGameResponse.<Game2048GameState>builder()
                    .success(true)
                    .message("Partida de 2048 iniciada")
                    .data(state)
                    .build();

        } catch (Exception e) {
            log.error("Error starting 2048 game for userId={}", userId, e);
            return ApiGameResponse.<Game2048GameState>builder()
                    .success(false)
                    .errorCode(Game2048ErrorCode.INTERNAL_ERROR.name())
                    .message("Error interno del servidor")
                    .build();
        }
    }

    public ApiGameResponse<Game2048GameState> finishGame(Game2048FinishRequest request) {
        try {
            if (request == null || request.getSessionId() == null) {
                return ApiGameResponse.<Game2048GameState>builder()
                        .success(false)
                        .errorCode(Game2048ErrorCode.SESSION_NOT_FOUND.name())
                        .message("Sesion no valida")
                        .build();
            }

            GameSession session = gameSessionRepository.findById(request.getSessionId()).orElse(null);

            if (session == null) {
                return ApiGameResponse.<Game2048GameState>builder()
                        .success(false)
                        .errorCode(Game2048ErrorCode.SESSION_NOT_FOUND.name())
                        .message("Sesion no encontrada")
                        .build();
            }

            if (session.getGameType() != Game.GAME2048) {
                return ApiGameResponse.<Game2048GameState>builder()
                        .success(false)
                        .errorCode(Game2048ErrorCode.SESSION_NOT_FOUND.name())
                        .message("La sesion no pertenece a 2048")
                        .build();
            }

            if (session.getEndedAt() != null) {
                Game2048GameState finished = readState(session.getState());
                finished.setSessionId(session.getId());
                return ApiGameResponse.<Game2048GameState>builder()
                        .success(false)
                        .errorCode(Game2048ErrorCode.GAME_FINISHED.name())
                        .message("La partida ya ha finalizado")
                        .data(finished)
                        .build();
            }

            if (request.getScore() < 0) {
                return ApiGameResponse.<Game2048GameState>builder()
                        .success(false)
                        .errorCode(Game2048ErrorCode.INVALID_SCORE.name())
                        .message("Puntuacion invalida")
                        .build();
            }

            Game2048GameState state = readState(session.getState());
            state.setScore(request.getScore());
            state.setBestTile(Math.max(0, request.getBestTile()));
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
                    "{\"bestTile\":%d,\"moves\":%d}",
                    Math.max(0, request.getBestTile()),
                    Math.max(0, request.getMoves())
            ));
            gameSessionRepository.save(session);

            return ApiGameResponse.<Game2048GameState>builder()
                    .success(true)
                    .message("Partida guardada")
                    .data(state)
                    .build();

        } catch (Exception e) {
            log.error("Error finishing 2048 game sessionId={}", request != null ? request.getSessionId() : null, e);
            return ApiGameResponse.<Game2048GameState>builder()
                    .success(false)
                    .errorCode(Game2048ErrorCode.INTERNAL_ERROR.name())
                    .message("Error interno del servidor")
                    .build();
        }
    }

    private String writeState(Game2048GameState state) {
        try {
            return objectMapper.writeValueAsString(state);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Game2048GameState readState(String json) {
        try {
            if (json == null || json.isBlank()) {
                return Game2048GameState.builder()
                        .score(0)
                        .bestTile(0)
                        .highScore(0)
                        .finished(false)
                        .build();
            }
            return objectMapper.readValue(json, Game2048GameState.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
