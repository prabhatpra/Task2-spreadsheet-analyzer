package com.prabhat.spreadsheet_analyzer.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayerStats {
   
    private String name;
    private List<Integer> points = new ArrayList<>();
    private List<Double> spending = new ArrayList<>();
    
    private int totalPoints = 0;
    private double totalSpending = 0.0;
    
    public void calculateTotals() {
        this.totalPoints = points.stream().mapToInt(Integer::intValue).sum();
        this.totalSpending = spending.stream().mapToDouble(Double::doubleValue).sum();
    }
    
    // Helper function for Countback: Gets a sorted list of points (Highest to Lowest)
    public List<Integer> getSortedPoints() {
        // Create a copy, sort it, and return. Note: Points include 0s for DQ/-.
        List<Integer> sortedPoints = new ArrayList<>(this.points);
        // Sort in descending order
        sortedPoints.sort(Collections.reverseOrder());
        return sortedPoints.stream().filter(p -> p > 0).collect(Collectors.toList());
    }

    // Helper function for Countback: Counts occurrences of a specific score
    public int countScoreOccurrences(int score) {
        return (int) this.points.stream().filter(p -> p == score).count();
    }
}