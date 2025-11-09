package Task2;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

import org.json.JSONObject;

public class WeatherAPIClient {

	
	    public static void main(String[] args) {
	        Scanner sc = new Scanner(System.in);

	        System.out.println("=== REST API CLIENT ===");
	        System.out.print("Enter city name (e.g., London, Delhi, Tokyo): ");
	        String city = sc.nextLine().trim();

	        try {
	            // Step 1: Get latitude and longitude using Open-Meteo geocoding API
	            String geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=" + city;
	            String geoResponse = getApiResponse(geoUrl);
	            JSONObject geoJson = new JSONObject(geoResponse);

	            if (!geoJson.has("results")) {
	                System.out.println(" City not found. Please check the spelling.");
	                return;
	            }

	            JSONObject location = geoJson.getJSONArray("results").getJSONObject(0);
	            double latitude = location.getDouble("latitude");
	            double longitude = location.getDouble("longitude");

	            System.out.println("\n Location found:");
	            System.out.println("City: " + location.getString("name"));
	            System.out.println("Country: " + location.getString("country"));
	            System.out.println("Latitude: " + latitude);
	            System.out.println("Longitude: " + longitude);

	            // Step 2: Fetch current weather using Open-Meteo API
	            String weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude +
	                                "&longitude=" + longitude + "&current_weather=true";

	            String weatherResponse = getApiResponse(weatherUrl);
	            JSONObject weatherJson = new JSONObject(weatherResponse);
	            JSONObject currentWeather = weatherJson.getJSONObject("current_weather");

	            System.out.println("\n Current Weather Data:");
	            System.out.println("Temperature: " + currentWeather.getDouble("temperature") + " °C");
	            System.out.println("Wind Speed: " + currentWeather.getDouble("windspeed") + " km/h");
	            System.out.println("Time: " + currentWeather.getString("time"));

	        } catch (Exception e) {
	            System.out.println("Error: " + e.getMessage());
	            e.printStackTrace();
	        } finally {
	            sc.close();
	        }
	    }

	    // Method to send GET request and return response as String
	    public static String getApiResponse(String urlString) throws Exception {
	        URL url = new URL(urlString);
	        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
	        conn.setRequestMethod("GET");

	        int responseCode = conn.getResponseCode();
	        if (responseCode != 200) {
	            throw new RuntimeException("HTTP GET Request Failed with Error Code: " + responseCode);
	        }

	        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
	        String inputLine;
	        StringBuilder response = new StringBuilder();

	        while ((inputLine = in.readLine()) != null) {
	            response.append(inputLine);
	        }
	        in.close();
	        return response.toString();
	    }
	}

