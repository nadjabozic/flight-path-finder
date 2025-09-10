# Flight Path Finder (Java)

## Description
This is a Java console application that finds paths between airports using a dataset of airports and routes.  
Users can input a start and destination airport and set a maximum number of paths to find.  
The application outputs paths into `.txt` files in the `paths/` folder.

## Features
- Read airports and routes from dataset files
- Find one path between two airports
- Find multiple paths up to a user-specified limit
- Save results in `paths/` folder
- Handles CSV and text file input
- Uses DFS (depth-limited) to find paths

## Technologies
- Java 11+ (or compatible)
- OpenCSV library for reading CSV files

## File Structure

```
flight-path-finder/
├─ src/
│  ├─ Main.java
│  └─ Airport.java
├─ dataset/
│  ├─ airports.dat        # primer sa par redova podataka
│  └─ routes.dat          # primer sa par redova podataka
├─ paths/                 # folder za output txt fajlove (može prazan)
├─ .gitignore
└─ README.md
```


## Requirements
- Java 11+ (or compatible)
- OpenCSV library
Download JAR from https://repo1.maven.org/maven2/com/opencsv/opencsv/  
Add it to your classpath when compiling and running

## How to Compile and Run

```
git clone https://github.com/nadjabozic/flight-path-finder.git
```

```
cd flight-path-finder/src
```

```
javac -cp ".;path/to/opencsv.jar" Main.java Airport.java
```

```
java -cp ".;path/to/opencsv.jar" Main
```


Follow the console prompts to input:
- Source airport code
- Destination airport code
- Maximum number of paths

## Dataset
- dataset/airports.dat – list of airports  
- dataset/routes.dat – list of flight routes  

## Output
- Paths are saved in paths/ folder as `.txt` files

