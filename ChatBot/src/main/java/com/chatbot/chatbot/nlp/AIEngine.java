package com.chatbot.chatbot.nlp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
public class AIEngine {
    @Value("${groq.api.key}")

    // private static final String API_KEY = System.getenv("GROQ_API_KEY");
    // private static final String API_KEY =
    // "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";
    private String API_KEY;
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "llama-3.3-70b-versatile";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public String getResponse(String userMessage) {
        try {
            String requestBody = """
                    {
                        "model": "%s",
                        "max_tokens": 500,
                        "messages": [
                            {
                                "role": "system",
                                "content": "You are a helpful assistant. Give short and clear answers."
                            },
                            {
                                "role": "user",
                                "content": "%s"
                            }
                        ]
                    }
                    """.formatted(MODEL, escapeJson(userMessage));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + API_KEY)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            return parseResponse(response.body());

        } catch (Exception e) {
            return "Sorry, I could not process your request right now. Please try again!";
        }
    }

    // private String parseResponse(String jsonResponse) {
    // try {
    // int contentIndex = jsonResponse.indexOf("\"content\":");
    // if (contentIndex == -1) return "I could not get a response.";

    // int start = jsonResponse.indexOf("\"", contentIndex + 10) + 1;
    // int end = jsonResponse.indexOf("\"", start);

    // if (start > 0 && end > start) {
    // return jsonResponse.substring(start, end)
    // .replace("\\n", "\n")
    // .replace("\\\"", "\"");
    // }
    // return "I received a response but could not read it properly.";
    // } catch (Exception e) {
    // return "Sorry, something went wrong parsing the response.";
    // }
    // }

    private String parseResponse(String jsonResponse) {
        try {
            // Print response for debugging
            System.out.println("Groq Response: " + jsonResponse);

            // Find "content" field after "message"
            int messageIndex = jsonResponse.indexOf("\"message\":");
            if (messageIndex == -1)
                return "I could not get a response.";

            int contentIndex = jsonResponse.indexOf("\"content\":", messageIndex);
            if (contentIndex == -1)
                return "I could not get a response.";

            // Find the actual text value
            int start = jsonResponse.indexOf("\"", contentIndex + 10) + 1;
            int end = jsonResponse.indexOf("\"", start);

            // Handle escaped characters in response
            while (end > 0 && jsonResponse.charAt(end - 1) == '\\') {
                end = jsonResponse.indexOf("\"", end + 1);
            }

            if (start > 0 && end > start) {
                return jsonResponse.substring(start, end)
                        .replace("\\n", "\n")
                        .replace("\\\"", "\"")
                        .replace("\\/", "/")
                        .replace("\\\\", "\\");
            }
            return "I received a response but could not read it properly.";
        } catch (Exception e) {
            System.out.println("Parse error: " + e.getMessage());
            return "Sorry, something went wrong parsing the response.";
        }
    }

    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}