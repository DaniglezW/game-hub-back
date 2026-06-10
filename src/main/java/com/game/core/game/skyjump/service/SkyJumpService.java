package com.game.core.game.skyjump.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.game.core.common.dto.ApiGameResponse;
import com.game.core.game.session.entity.Game;
import com.game.core.game.session.entity.GameResult;
import com.game.core.game.session.entity.GameSession;
import com.game.core.game.session.repository.GameSessionRepository;
import com.game.core.game.skyjump.dto.SkyJumpErrorCode;
import com.game.core.game.skyjump.dto.SkyJumpFinishRequest;
import com.game.core.game.skyjump.dto.SkyJumpGameState;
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
public class SkyJumpService {

    private final GameSessionRepository gameSessionRepository;
    private final UsersRepository usersRepository;
    private final ObjectMapper objectMapper;

    public ApiGameResponse<SkyJumpGameState> startGame(Long userId) {
        try {
            if (userId == null) {
                return ApiGameResponse.<SkyJumpGameState>builder()
                        .success(false)
                        .errorCode(SkyJumpErrorCode.USER_NOT_FOUND.name())
                        .message("Usuario no valido")
                        .build();
            }

            var user = usersRepository.findById(userId);
            if (user.isEmpty()) {
                return ApiGameResponse.<SkyJumpGameState>builder()
                        .success(false)
                        .errorCode(SkyJumpErrorCode.USER_NOT_FOUND.name())
                        .message("Usuario no encontrado")
                        .build();
            }

            int highScore = gameSessionRepository.findHighScoreByUserAndGameType(userId, Game.SKYJUMP);

            SkyJumpGameState state = SkyJumpGameState.builder()
                    .score(0)
                    .maxHeight(0)
                    .highScore(highScore)
                    .finished(false)
                    .build();

            GameSession session = GameSession.builder()
                    .user(user.get())
                    .balance(0)
                    .gameType(Game.SKYJUMP)
                    .score(0)
                    .startedAt(Instant.now())
                    .state(writeState(state))
                    .build();

            session = gameSessionRepository.save(session);
            state.setSessionId(session.getId());

            return ApiGameResponse.<SkyJumpGameState>builder()
                    .success(true)
                    .message("Partida de Sky Jump iniciada")
                    .data(state)
                    .build();

        } catch (Exception e) {
            log.error("Error starting sky jump game for userId={}", userId, e);
            return ApiGameResponse.<SkyJumpGameState>builder()
                    .success(false)
                    .errorCode(SkyJumpErrorCode.INTERNAL_ERROR.name())
                    .message("Error interno del servidor")
                    .build();
        }
    }

    public ApiGameResponse<SkyJumpGameState> finishGame(SkyJumpFinishRequest request) {
        try {
            if (request == null || request.getSessionId() == null) {
                return ApiGameResponse.<SkyJumpGameState>builder()
                        .success(false)
                        .errorCode(SkyJumpErrorCode.SESSION_NOT_FOUND.name())
                        .message("Sesion no valida")
                        .build();
            }

            GameSession session = gameSessionRepository.findById(request.getSessionId()).orElse(null);

            if (session == null) {
                return ApiGameResponse.<SkyJumpGameState>builder()
                        .success(false)
                        .errorCode(SkyJumpErrorCode.SESSION_NOT_FOUND.name())
                        .message("Sesion no encontrada")
                        .build();
            }

            if (session.getGameType() != Game.SKYJUMP) {
                return ApiGameResponse.<SkyJumpGameState>builder()
                        .success(false)
                        .errorCode(SkyJumpErrorCode.SESSION_NOT_FOUND.name())
                        .message("La sesion no pertenece a Sky Jump")
                        .build();
            }

            if (session.getEndedAt() != null) {
                SkyJumpGameState finished = readState(session.getState());
                finished.setSessionId(session.getId());
                return ApiGameResponse.<SkyJumpGameState>builder()
                        .success(false)
                        .errorCode(SkyJumpErrorCode.GAME_FINISHED.name())
                        .message("La partida ya ha finalizado")
                        .data(finished)
                        .build();
            }

            if (request.getScore() < 0) {
                return ApiGameResponse.<SkyJumpGameState>builder()
                        .success(false)
                        .errorCode(SkyJumpErrorCode.INVALID_SCORE.name())
                        .message("Puntuacion invalida")
                        .build();
            }

            SkyJumpGameState state = readState(session.getState());
            state.setScore(request.getScore());
            state.setMaxHeight(Math.max(0, request.getMaxHeight()));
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
                    "{\"maxHeight\":%d,\"platformsJumped\":%d}",
                    Math.max(0, request.getMaxHeight()),
                    Math.max(0, request.getPlatformsJumped())
            ));
            gameSessionRepository.save(session);

            return ApiGameResponse.<SkyJumpGameState>builder()
                    .success(true)
                    .message("Partida guardada")
                    .data(state)
                    .build();

        } catch (Exception e) {
            log.error("Error finishing sky jump game sessionId={}", request != null ? request.getSessionId() : null, e);
            return ApiGameResponse.<SkyJumpGameState>builder()
                    .success(false)
                    .errorCode(SkyJumpErrorCode.INTERNAL_ERROR.name())
                    .message("Error interno del servidor")
                    .build();
        }
    }

    private String writeState(SkyJumpGameState state) {
        try {
            return objectMapper.writeValueAsString(state);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private SkyJumpGameState readState(String json) {
        try {
            if (json == null || json.isBlank()) {
                return SkyJumpGameState.builder()
                        .score(0)
                        .maxHeight(0)
                        .highScore(0)
                        .finished(false)
                        .build();
            }
            return objectMapper.readValue(json, SkyJumpGameState.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
