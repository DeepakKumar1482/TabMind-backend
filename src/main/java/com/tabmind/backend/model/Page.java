package com.tabmind.backend.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "pages")
public class Page {

    @Id
    private String id;

    @Indexed
    private String sessionId;

    private String workspaceId;

    @NotBlank
    private String url;

    private String title;

    private String content;

    private String summary;

    private List<String> tags = new ArrayList<>();

    private List<Double> embedding = new ArrayList<>();

    private ReadStatus readStatus = ReadStatus.UNREAD;

    private String note;

    private Instant capturedAt = Instant.now();
}
