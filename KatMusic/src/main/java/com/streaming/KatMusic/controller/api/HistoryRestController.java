package com.streaming.KatMusic.controller.api;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.streaming.KatMusic.model.PlayHistory;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.service.PlayHistoryService;
import com.streaming.KatMusic.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/history")
@RequiredArgsConstructor
public class HistoryRestController {

    private final PlayHistoryService playHistoryService;
    private final UserService userService;

    @GetMapping("/recent")
    public List<PlayHistory> getRecentHistory(Principal principal) {
        if (principal == null) {
            return List.of();
        }
        User user = userService.getUserByEmail(principal.getName());
        return playHistoryService.getRecentPlays(user);
    }
}
