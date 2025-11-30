package com.prabhat.spreadsheet_analyzer.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.prabhat.spreadsheet_analyzer.model.PlayerStats;
import com.prabhat.spreadsheet_analyzer.service.impl.LeaderboardServiceImpl;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    @Autowired
    private LeaderboardServiceImpl leaderboardService;

    @PostMapping("/upload")
    public ResponseEntity<List<PlayerStats>> uploadLeaderboard(@RequestParam("file") MultipartFile file) throws Exception {
        List<PlayerStats> stats = leaderboardService.readLeaderboard(file.getInputStream());
        return ResponseEntity.ok(stats); // 200 OK automatically
    }
}
