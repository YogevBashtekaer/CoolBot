package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.Unirest;
import com.mashape.unirest.http.exceptions.UnirestException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * מחלקה שמבצעת Toonify לתמונות באמצעות DeepAI API
 */
public class DeepAIApi {

    private static final String API_URL = "https://api.deepai.org/api/toonify";
    private final String apiKey;

    public DeepAIApi(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * שולח תמונה כ-URL ל-DeepAI ומחזיר את ה-URL של התמונה המעובדת
     */
    public String toonify(String imageUrl) {
        try {
            HttpResponse<String> response = Unirest.post(API_URL)
                    .header("api-key", apiKey)
                    .field("image", imageUrl)
                    .asString();

            if (response.getStatus() == 200) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.getBody());
                if (root.has("output_url")) {
                    return root.get("output_url").asText();
                }
            } else {
                System.err.println("DeepAI API error: " + response.getBody());
            }
        } catch (UnirestException | IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * שולח תמונה מקומית כ-InputStream ל-DeepAI ומחזיר InputStream לתמונה המעובדת
     */
    public InputStream toonify(InputStream inputImageStream) {
        File tempImage = null;

        try {
            // צור קובץ זמני
            tempImage = File.createTempFile("input", ".png");
            Files.copy(inputImageStream, tempImage.toPath(), StandardCopyOption.REPLACE_EXISTING);

            HttpResponse<String> response = Unirest.post(API_URL)
                    .header("api-key", apiKey)
                    .field("image", tempImage)
                    .asString();

            if (response.getStatus() == 200) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.getBody());
                if (root.has("output_url")) {
                    String outputUrl = root.get("output_url").asText();
                    return new URL(outputUrl).openStream();
                }
            } else {
                System.err.println("DeepAI API error: " + response.getBody());
            }

        } catch (IOException | UnirestException e) {
            e.printStackTrace();
        } finally {
            // מחק את הקובץ הזמני
            if (tempImage != null && tempImage.exists()) {
                tempImage.delete();
            }
        }

        return null;
    }
}
