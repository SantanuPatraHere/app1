package com.example;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class GeminiApiExample {
    private static final String API_KEY = "YOUR_GEMINI_API_KEY";
    private static final String ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";

    public static void main(String[] args) {
        try {
            // Create request JSON body
            JsonObject textPart = new JsonObject();
            textPart.addProperty("text", "Explain how AI works in a few words");

            JsonObject partWrapper = new JsonObject();
            partWrapper.add("parts", new Gson().toJsonTree(new JsonObject[]{textPart}));

            JsonObject contentWrapper = new JsonObject();
            contentWrapper.add("contents", new Gson().toJsonTree(new JsonObject[]{partWrapper}));

            String requestBody = new GsonBuilder().setPrettyPrinting().create().toJson(contentWrapper);

            // Create HttpClient
            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT + "?key=" + API_KEY))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();

            // Send request
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // Print raw response
            System.out.println("Response: " + response.body());

            // Parse JSON response (optional)
            JsonObject jsonResponse = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray candidates = jsonResponse.getAsJsonArray("candidates");

            if (candidates != null && candidates.size() > 0) {
                JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
                JsonArray parts = firstCandidate.getAsJsonArray("content")
                        .get(0).getAsJsonObject().getAsJsonArray("parts");
                String outputText = parts.get(0).getAsJsonObject().get("text").getAsString();
                System.out.println("Model Output: " + outputText);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
