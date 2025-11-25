package com.streaming.KatMusic.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.streaming.KatMusic.model.Music;

public interface MusicRepo extends JpaRepository<Music, Long> {
  

    
}
