#  Spreadsheet Analyzer - Leaderboard Ranking Service

This project is a Spring Boot REST API that reads a leader-board spreadsheet(Excel file), calculates player points, spending totals, applies multiple ranking rules, and returns the final sorted leader-board.

 The service support .xls and .xlsx formats and processes complex tables including dynamic rows, split sections, DQ handling and multi-column scoring.
 
#  Features:-

Upload Excel file and automatically read leader-board 

- Extract: 
     - Player names
     - Per-race points
     - per-race spending
 
- Calculate
     - Total points
     - Total Spending
     
- Apply ranking rules:
     - Highest total points
     - Lower total spending
     - Countback(compare highest individual scores)
     - Compare number of occurrences of those scores
     
# Technologies Used and Configuration files(pom.xml):-

  - Backend
      - Java 17
      - Spring Boot 3.8.x
      - Spring Web
      - Lombok
      - DevTool
      - Apache POI
      
  - Build Tool 
      - maven
      
  
# Excel Reading Technology:-
This project user Apache POI to read process Excel spreadsheets.

   - Why Apache POI 
      - Supports .xls and .xlsx
      - Can read numeric, string, and formula cells
      - DataFormatter ensures clean text extraction 
      - Industry standard for Java Excel processing
      - Works smoothly with Spring Boot inputStream      
      
      
  - Components Used 
      - WorkbookFactory
      - Workbook
      - Sheet
      - Row
      - Cell
      - DataFormatter
      
# API Endpoint:-

  - Request:-
     - Multipart file: file
     
  - Endpoint 
     - POST http://localhost:8087/api/leaderboard/upload
     - form-data:
     - file: <leaderboard.xlsx>    
     
  - Response: JSON array of players with:
     - name
     - points list
     - spending list
     - totalPoints
     - totalSpending
     - sorted final ranking     
     
     
# Assumptions:- 
  
   - The Excel file(.xlsx) has a predefined format, where each row represents a player and each column represents a round score.
   
   
   - Player names are unique, and all scores are numeric and valid.
   
   
   - The total number of players and rounds is fixed.
   
   
   - Rankings are calculated based on cumulative points; tie-breaker logic is consistent.
   
   
   - The backend is built with Spring Boot and runs on Java 17, using Apache POI library to read Excel files.
   
   
   - All required dependencies (Spring Boot, Apache POI, Maven) are installed.
   
   
   - Users upload only valid Excel files and view/update the leaderboard accordingly.     


# Improvements if Given More Time:-
       
       
  - Add complete JUnit / Mockito testcases
  - Add Swagger/OpenAPI UI
  - Validate corrupted Excel formats 
  - Generate downloadable ranked Excel/CSV file
  
 
# Create By:- 

   - Prabhat Prajapati
   - Email: prabhatprajapati01@gmail.com
   
   
 