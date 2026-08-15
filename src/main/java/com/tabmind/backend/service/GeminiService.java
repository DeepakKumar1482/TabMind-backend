package com.tabmind.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.List;

@Service
public class GeminiService {

    private static final String MODEL = "gemini-2.5-flash";
    private static final int MAX_CONTENT_CHARS = 8000;

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;

    public GeminiService(@Value("${gemini.api.key}") String apiKey) {
        this.apiKey = apiKey;
        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta")
                .build();
    }

    public record AiResult(String summary, List<String> tags) {}

    public AiResult process(String title, String content) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY not set — add it to backend/.env");
        }

        String text = title + "\n\n" + content;
        if (text.length() > MAX_CONTENT_CHARS) {
            text = text.substring(0, MAX_CONTENT_CHARS);
        }

        ObjectNode body = objectMapper.createObjectNode();
        ArrayNode parts = body.putArray("contents").addObject().putArray("parts");
        parts.addObject().put("text",
                "Summarize this web page in 1-2 sentences and give up to 3 short topical tags.\n\n"
                        + "Title: " + title + "\n\nContent:\n" + text);

        ObjectNode generationConfig = body.putObject("generationConfig");
        generationConfig.put("responseMimeType", "application/json");
        generationConfig.set("responseSchema", buildResponseSchema());

        JsonNode response = restClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/models/{model}:generateContent")
                        .queryParam("key", apiKey)
                        .build(MODEL))
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(JsonNode.class);

        String jsonText = response
                .path("candidates").path(0)
                .path("content").path("parts").path(0)
                .path("text").asText("{}");

        JsonNode parsed;
        try {
            parsed = objectMapper.readTree(jsonText);
        } catch (Exception e) {
            throw new IllegalStateException("Gemini returned malformed JSON: " + jsonText, e);
        }

        String summary = parsed.path("summary").asText(null);
        List<String> tags = new ArrayList<>();
        for (JsonNode tag : parsed.path("tags")) {
            tags.add(tag.asText());
        }
        return new AiResult(summary, tags);
    }

    private ObjectNode buildResponseSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "OBJECT");
        ObjectNode properties = schema.putObject("properties");
        properties.putObject("summary").put("type", "STRING");
        ObjectNode tagsSchema = properties.putObject("tags");
        tagsSchema.put("type", "ARRAY");
        tagsSchema.putObject("items").put("type", "STRING");
        schema.putArray("required").add("summary").add("tags");
        return schema;
    }
}
