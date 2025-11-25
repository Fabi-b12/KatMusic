package com.streaming.KatMusic.service;

import com.streaming.KatMusic.model.PlayHistory;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.model.Music;
import com.streaming.KatMusic.repository.PlayHistoryRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PlayHistoryService {

    @Autowired
    private PlayHistoryRepo playHistoryRepo;

    public PlayHistory recordPlay(User user, Music music) {
        PlayHistory playHistory = new PlayHistory(user, music);
        return playHistoryRepo.save(playHistory);
    }

    public List<PlayHistory> getUserPlayHistory(User user) {
        return playHistoryRepo.findByUserOrderByPlayedAtDesc(user);
    }
    public List<PlayHistory> getRecentPlays(User user) {
        return playHistoryRepo.findTop10ByUserOrderByPlayedAtDesc(user);
    }
    public List<PlayHistory> getPlayHistoryInRange(User user, LocalDateTime start, LocalDateTime end) {
        return playHistoryRepo.findByUserAndPlayedAtBetweenOrderByPlayedAtDesc(user, start, end);
    }

    public List<Object[]> getPlayStatistics(User user) {
        return playHistoryRepo.findPlayStatisticsByUser(user);
    }

    public long getPlayCount(User user, Music music) {
        return playHistoryRepo.countByUserAndMusic(user, music);
    }
}
