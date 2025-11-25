package com.streaming.KatMusic.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "play_history")
public class PlayHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPlayHistory;

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_user", nullable = false)
    private User user;

    @NotNull(message = "Music is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_music", nullable = false)
    private Music music;

    @NotNull(message = "Played at timestamp is required")
    @Column(nullable = false)
    private LocalDateTime playedAt;

    public PlayHistory(User user, Music music) {
        this.user = user;
        this.music = music;
        this.playedAt = LocalDateTime.now();
    }
}
