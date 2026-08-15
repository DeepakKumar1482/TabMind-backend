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

    // Coarse bucket for auto-workspace assignment (Phase 3). Kept separate
    // from the free-text `tags` — tags are descriptive, category is a fixed
    // small set so it's usable as a grouping key.
    private static final List<String> CATEGORIES = List.of(
            "Work", "Development", "Research", "Shopping", "Social Media",
            "News", "Entertainment", "Finance", "Travel", "Reference", "Other"
    );

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;

    public GeminiService(@Value("${gemini.api.key}") String apiKey) {
        this.apiKey = apiKey;
        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta")
                .build();
    }

    public record AiResult(String summary, List<String> tags, String category) {}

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
                "Summarize this web page in 1-2 sentences, give up to 3 short topical tags, "
                        + "and classify it into exactly one category from the given enum.\n\n"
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
        String category = parsed.path("category").asText("Other");
        if (!CATEGORIES.contains(category)) {
            category = "Other";
        }
        return new AiResult(summary, tags, category);
    }

    private ObjectNode buildResponseSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "OBJECT");
        ObjectNode properties = schema.putObject("properties");
        properties.putObject("summary").put("type", "STRING");
        ObjectNode tagsSchema = properties.putObject("tags");
        tagsSchema.put("type", "ARRAY");
        tagsSchema.putObject("items").put("type", "STRING");
        ObjectNode categorySchema = properties.putObject("category");
        categorySchema.put("type", "STRING");
        ArrayNode categoryEnum = categorySchema.putArray("enum");
        CATEGORIES.forEach(categoryEnum::add);
        schema.putArray("required").add("summary").add("tags").add("category");
        return schema;
    }
}
