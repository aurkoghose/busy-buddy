# Busy Buddy

A browser-based Java program that helps Purdue students check how busy campus parking lots and study spaces are using student-submitted ratings.

## Project Goal

Students often waste time searching for available parking or study spaces on campus. This project aims to help students make better decisions by allowing them to report and view busyness levels at different campus locations.

## MVP Features

- Display a list of campus study spaces and parking lots.
- Allow users to submit busyness ratings (Empty, Moderate, Busy, or Full).
- Allow users to view the most recent busyness rating for each location.
- Includes timestamps of most recent rating.

## Campus Locations

- WALC, PMU, Northwestern Garage, Co-Rec, Hicks Library

## Future Plans

- Use historical data to identify peak hours.
- Combine multiple student reports to estimate crowd levels.
- Suggest nearby locations based on busyness levels.
- View historical reports.

## Tech Stack

- **Language:** Java
- **Frontend:** HTML and CSS
- **Libraries:** LocalDateTime, ArrayList, HashMap, FileReader, BufferedReader, and FileWriter
- **Data Storage:** Local CSV file for storing locations, ratings, and timestamps
- **Interface:** Browser-based dashboard
- **Build and Packaging:** Makefile and JAR
- **External Data Sources:** None

## Development Plan

1. Set up the project and GitHub repository.
2. Adapt Week 10 HTTP server from Wordle tutorial.
3. Create a list of campus locations and browser dashboard.
4. Allow users to submit busyness ratings through HTML form.
5. Save submitted ratings and timestamps to a CSV file.
6. Read the CSV file and display latest ratings.
7. Test the MVP and handle invalid inputs.
8. Implement historical report viewing on another branch.
9. Finalize documentation and package application.
