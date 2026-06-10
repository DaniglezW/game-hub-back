package com.game.core.common.util;

public final class Constants {

    private Constants() {
        throw new IllegalStateException("Constants class");
    }

    public static final String API_BASE = "/api/practice/v1";

    public static final String API_TRANSACTIONS = "/api/transactions/v1";

    public static final String API_BLACKJACK = "/api/blackjack/v1";

    public static final String API_PACMAN = "/api/pacman/v1";

    public static final String API_ASTEROIDS = "/api/asteroids/v1";

    public static final String API_PONG = "/api/pong/v1";

    public static final String API_TRON = "/api/tron/v1";

    public static final String API_TANKS = "/api/tanks/v1";

    public static final String API_INVADERS = "/api/invaders/v1";

    public static final String API_GAME2048 = "/api/game2048/v1";

    public static final String API_SNAKE = "/api/snake/v1";

    public static final String API_SKYJUMP = "/api/skyjump/v1";

    public static final String AUTH = "/auth";

    public static final long EXPIRATION_TIME = 86400000; // 1 día en milisegundos

    public static final int ERROR_CODE = 2;

    public static final String ACCESS_TOKEN = "accessToken";

}
