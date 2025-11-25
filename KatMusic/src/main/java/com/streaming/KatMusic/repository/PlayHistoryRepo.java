package com.streaming.KatMusic.repository;

import com.streaming.KatMusic.model.PlayHistory;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.model.Music;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para gestionar el historial de reproducciones.
 */
@Repository
public interface PlayHistoryRepo extends JpaRepository<PlayHistory, Long> {

    /**
     * Obtener el historial de reproducciones de un usuario, ordenado por fecha descendente
     */
    List<PlayHistory> findByUserOrderByPlayedAtDesc(User user);

    /**
     * Obtener el historial de reproducciones de un usuario en un rango de fechas
     */
    List<PlayHistory> findByUserAndPlayedAtBetweenOrderByPlayedAtDesc(User user, LocalDateTime start, LocalDateTime end);

    /**
     * Obtener las últimas N reproducciones de un usuario
     */
    List<PlayHistory> findTop10ByUserOrderByPlayedAtDesc(User user);

    /**
     * Contar reproducciones de una canción por un usuario
     */
    long countByUserAndMusic(User user, Music music);

    /**
     * Obtener estadísticas de reproducciones por canción para un usuario
     */
    @Query("SELECT ph.music, COUNT(ph) as playCount FROM PlayHistory ph WHERE ph.user = :user GROUP BY ph.music ORDER BY playCount DESC")
    List<Object[]> findPlayStatisticsByUser(@Param("user") User user);
}
