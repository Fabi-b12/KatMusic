package com.streaming.KatMusic.controller;

import com.streaming.KatMusic.model.PlayHistory;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.service.PlayHistoryService;
import com.streaming.KatMusic.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/history")
public class HistoryController {

    @Autowired
    private PlayHistoryService playHistoryService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String showHistory(Model model, Principal principal) {
        User user = userService.getUserByEmail(principal.getName());
        List<PlayHistory> history = playHistoryService.getUserPlayHistory(user);
        List<PlayHistory> recentPlays = playHistoryService.getRecentPlays(user);

        model.addAttribute("history", history);
        model.addAttribute("recentPlays", recentPlays);
        return "history";
    }

}
