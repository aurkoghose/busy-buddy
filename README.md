# Busy Buddy

A browser-based Java program that helps Purdue students check how busy campus parking lots and study spaces are using student-submitted ratings.

## The Problem

Students often waste time searching for available parking or study spaces on campus. This project aims to help students make better decisions by allowing them to report and view busyness levels at different campus locations.

## MVP Features

- Display a list of campus study spaces and parking lots.
- Allow users to submit busyness ratings (Empty, Moderate, Busy, or Full).
- Allow users to view the most recent busyness rating for each location.
- Display timestamps along with most recent rating.

## Additional Features

- Display all reports submitted in the past hour for each location.
- Display recent reports in reverse chronological order.

## Campus Locations

- WALC, PMU, Northwestern Avenue Garage, Co-Rec, Hicks Library

## How it Works

Java's built-in HttpServer starts a local web server on port 8080 which can be opened by a user in their browser. When opened, the server reads from a CSV file and populates the site with the latest rating at each location alongside any reports in the past hour. Placeholders in the HTML are replaced with user-entered data if it exists. To send a report, the user selects one of five pre-determined locations and selects a busyness rating for it, which sends an HTTP POST request to the server.
If the value is deemed valid by Java, it adds the location, rating, and current timestamp to the CSV file. The server then redirects the browser to the dashboard, which retrieves the updated reports and displays them.

## System Diagram and Example Input/Output

![BusyBuddy System Diagram](systemDiagramCS193.png)

Example Input: Select WALC as location and select Moderate as busyness rating.
Example Output: The dashboard displays Moderate | Nov 29, 10:00 PM under WALC and includes this submission in past-hour reports.

## Tech Stack

- **Language:** Java
- **Frontend:** HTML and CSS
- **Libraries:** Built-in Java APIs for HTTP requests, collections, date/time processing, and file I/O
- **Data Storage:** Local CSV file for storing locations, ratings, and timestamps
- **Interface:** Browser-based dashboard
- **Build and Packaging:** Makefile and JAR
- **External Data Sources:** None

## Setup Instructions

In order to run BusyBuddy you need Java (JDK 17 or newer), Git, Make, and a web browser. First, clone the GitHub repository
and go to the project directory using these commands:
```
git clone https://github.com/aurkoghose/busy-buddy.git
cd busy-buddy
```
After this, compile and package the JAR file using make, and start it with run:
```
make
make run
```
Once the server starts, open http://localhost:8080 in your web browser to access Busy Buddy. To close, put Ctrl+C into the terminal.

## Roadmap

- [x] Set up the project and GitHub repository.
- [x] Adapt Week 10 HTTP server from Wordle tutorial. 
- [x] Create a list of campus locations and browser dashboard. 
- [x] Allow users to submit busyness ratings through HTML form. 
- [x] Save submitted ratings and timestamps to a CSV file. 
- [x] Read the CSV file and display latest ratings. 
- [x] Test the MVP and handle invalid inputs. 
- [x] Implement historical report viewing on another branch. 
- [x] Finalize documentation and package application. 
- [ ] Use historical data to identify peak hours. 
- [ ] Combine multiple student reports to estimate crowd levels. 
- [ ] Suggest nearby locations based on busyness levels. 

## Demo

[Youtube Link](https://www.youtube.com/watch?v=rIdhTNRpJaw)
