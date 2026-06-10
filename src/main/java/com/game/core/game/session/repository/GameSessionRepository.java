package com.game.core.game.session.repository;

import com.game.core.game.session.entity.Game;
import com.game.core.game.session.entity.GameSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface GameSessionRepository extends JpaRepository<GameSession, Long> {

    @Query("""
            SELECT COALESCE(MAX(gs.score), 0)
            FROM GameSession gs
            WHERE gs.user.id = :userId
              AND gs.gameType = :gameType
              AND gs.score IS NOT NULL
            """)
    int findHighScoreByUserAndGameType(@Param("userId") Long userId, @Param("gameType") Game gameType);

}
