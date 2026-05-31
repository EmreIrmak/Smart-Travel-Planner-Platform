package util;

import models.City;
import models.WeatherState;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JsonDataLoader {
    
    /**
     * Reads the cities.json file.
     * Note: Since the current cities.json contains text lines rather than strict JSON,
     * this loader uses a regex-based approach to parse the provided format.
     * If you switch to an actual JSON format later, you can replace this with a library like Gson or Jackson.
     */
    public static List<City> loadCities(String filePath) {
        List<City> cities = new ArrayList<>();
        // Regex to parse lines like: 1: Ankara (Pop: 5317215, Area: 25615,0 km2, Temp: 15,0C, SUNNY)
        // Adjusting to handle commas in numbers as decimals.
        Pattern pattern = Pattern.compile("(?:\\d+:\\s*)?([^\\(]+)\\s*\\(Pop:\\s*(\\d+),\\s*Area:\\s*([\\d,.]+)\\s*km2,\\s*Temp:\\s*([-\\d,.]+)[°]?C,\\s*([A-Z]+)\\)");

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                Matcher matcher = pattern.matcher(line);
                if (matcher.find()) {
                    String name = matcher.group(1).trim();
                    long population = Long.parseLong(matcher.group(2));
                    // Replace comma with dot for double parsing
                    double area = Double.parseDouble(matcher.group(3).replace(",", "."));
                    double temp = Double.parseDouble(matcher.group(4).replace(",", "."));
                    WeatherState weather = WeatherState.valueOf(matcher.group(5));
                    
                    cities.add(new City(name, population, area, temp, weather));
                } else {
                    System.err.println("Could not parse line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the cities file: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Error parsing data: " + e.getMessage());
        }
        
        return cities;
    }
}
