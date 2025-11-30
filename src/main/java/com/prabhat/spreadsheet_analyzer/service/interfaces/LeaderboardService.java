package com.prabhat.spreadsheet_analyzer.service.interfaces;

import java.io.InputStream;
import java.util.List;

import com.prabhat.spreadsheet_analyzer.model.PlayerStats;

public interface LeaderboardService {

	 List<PlayerStats> readLeaderboard(InputStream inputStream) throws Exception;
}
