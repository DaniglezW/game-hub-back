package com.game.core.common.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiGameResponse<T> {

    private boolean success;
    private String message;
    private String errorCode;
    private T data;

}

