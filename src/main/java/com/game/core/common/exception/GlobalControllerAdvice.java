package com.game.core.common.exception;

import com.game.core.common.dto.ApiGameResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalControllerAdvice {

    private static final Logger log = LoggerFactory.getLogger(GlobalControllerAdvice.class);

    @ExceptionHandler(PracticeException.class)
    public ResponseEntity<ApiGameResponse<Object>> handlePracticeException(PracticeException ex) {

        return ResponseEntity.ok(
                ApiGameResponse.builder()
                        .success(false)
                        .errorCode(String.valueOf(ex.getCode()))
                        .message(ex.getMessage())
                        .build()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiGameResponse<Object>> handleGeneric(Exception ex) {
        log.error("Unhandled exception", ex);

        return ResponseEntity.ok(
                ApiGameResponse.builder()
                        .success(false)
                        .errorCode("INTERNAL_ERROR")
                        .message("Error interno del servidor")
                        .build()
        );
    }
}