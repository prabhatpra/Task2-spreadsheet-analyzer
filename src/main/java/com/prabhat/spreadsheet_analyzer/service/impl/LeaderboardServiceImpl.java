package com.prabhat.spreadsheet_analyzer.service.impl;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;

import com.prabhat.spreadsheet_analyzer.model.PlayerStats;
import com.prabhat.spreadsheet_analyzer.service.interfaces.LeaderboardService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class LeaderboardServiceImpl implements LeaderboardService {

    @Override
    public List<PlayerStats> readLeaderboard(InputStream inputStream) throws Exception {

        Workbook workbook = WorkbookFactory.create(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        DataFormatter formatter = new DataFormatter(); 
        
        List<PlayerStats> allPlayers = new ArrayList<>();
        int lastRow = sheet.getLastRowNum();
        int pointsSectionEndRow = -1;

        log.info("Starting spreadsheet scan to find 'Spent' header.");

         for (int rowIndex = 1; rowIndex <= lastRow; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;

            Cell checkCell = row.getCell(2); 
            String cellValue = formatter.formatCellValue(checkCell).trim(); 
            
            if (cellValue.equalsIgnoreCase("Spent") || cellValue.equalsIgnoreCase("$m")) { 
                log.info("SUCCESS: Found table break header ('{}') at row {}. Ending points section at row {}.",
                        cellValue, rowIndex, rowIndex - 1);
                pointsSectionEndRow = rowIndex - 1; 
                break; 
            }
        }
        
        if (pointsSectionEndRow == -1) {
            log.error("FATAL: Could not determine the end of the Points table (missing 'Spent' or '$m' header).");
            throw new IllegalStateException("Could not determine the end of the Points table.");
        }

        for (int rowIndex = 1; rowIndex <= pointsSectionEndRow; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;

            String playerName = getCellString(row.getCell(1)); 
            
            if (playerName.isEmpty() || playerName.equalsIgnoreCase("Player") || 
                playerName.equalsIgnoreCase("Pts") || playerName.equalsIgnoreCase("Points") ||
                playerName.equalsIgnoreCase("Total") || playerName.contains("SUM") ||
                playerName.equalsIgnoreCase("Points Totals")) {
                log.debug("Skipping non-player row at Row {}: '{}'", rowIndex, playerName);
                continue;
            }
            
            Cell col2Cell = row.getCell(2);
            if (col2Cell != null && col2Cell.getCellType() == CellType.STRING && 
                !col2Cell.getStringCellValue().trim().matches("^\\d+(\\.\\d+)?$")) {
                 continue;
            }
            
            PlayerStats player = new PlayerStats();
            player.setName(playerName);

            for (int col = 2; col <= 25 && col < row.getLastCellNum(); col++) {
                String raw = getCellString(row.getCell(col));
                player.getPoints().add(parseScore(raw));
            }

            allPlayers.add(player);
        }
        
        log.info("PHASE 2 complete. Found {} valid players.", allPlayers.size());

        int spendingStartRow = pointsSectionEndRow + 2; 
        int playerIndex = 0;
        
        for (int rowIndex = spendingStartRow; rowIndex <= lastRow; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;
            
            if (playerIndex >= allPlayers.size()) {
                 log.debug("Stopping spending scan. Processed data for all found players.");
                 break; 
            }

            PlayerStats player = allPlayers.get(playerIndex);
            
            for (int col = 2; col <= 25 && col < row.getLastCellNum(); col++) {
                String raw = getCellString(row.getCell(col));
                player.getSpending().add(parseSpending(raw));
            }
            
            playerIndex++;
        }

        for (PlayerStats p : allPlayers) {
            p.calculateTotals();
        }
        
        Comparator<PlayerStats> rankingComparator = 
            Comparator.comparing(PlayerStats::getTotalPoints, Comparator.reverseOrder())
            .thenComparing(PlayerStats::getTotalSpending)
            .thenComparing((p1, p2) -> compareCountback(p1, p2))
            .thenComparing(PlayerStats::getName);
        
        allPlayers.sort(rankingComparator);
        
        log.info("Leaderboard processing complete. Final ranked list of {} players ready.", allPlayers.size());

        return allPlayers;
    }

    private int compareCountback(PlayerStats p1, PlayerStats p2) {
        List<Integer> p1SortedScores = p1.getSortedPoints();
        List<Integer> p2SortedScores = p2.getSortedPoints();

        int size1 = p1SortedScores.size();
        int size2 = p2SortedScores.size();
        int minSize = Math.min(size1, size2);

        for (int i = 0; i < minSize; i++) {
            int score1 = p1SortedScores.get(i);
            int score2 = p2SortedScores.get(i);

            int scoreComparison = Integer.compare(score2, score1);
            if (scoreComparison != 0) return scoreComparison;

            int count1 = p1.countScoreOccurrences(score1);
            int count2 = p2.countScoreOccurrences(score2);
            
            int countComparison = Integer.compare(count2, count1);
            if (countComparison != 0) return countComparison;
        }

        return Integer.compare(size2, size1);
    }
    
    private String getCellString(Cell cell) {
        if (cell == null) return "";
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell).trim();
    }

    private int parseScore(String raw) {
        if (raw == null || raw.equalsIgnoreCase("D$Q") || raw.equals("-") || raw.isEmpty())
            return 0;

        try {
            return (int) Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            return 0; 
        }
    }

    private double parseSpending(String raw) {
        if (raw == null || raw.equalsIgnoreCase("D$Q") || raw.equals("-") || raw.isEmpty())
            return 0.0;

        raw = raw.replace("$", "").trim();

        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
