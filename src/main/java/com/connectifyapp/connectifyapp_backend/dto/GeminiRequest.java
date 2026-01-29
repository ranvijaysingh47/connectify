package com.connectifyapp.connectifyapp_backend.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class GeminiRequest {
    private List<Content> contents;

    @Data
    public static class Content {
        private List<Part> parts;
    }

    @Data
    public static class Part {
        private String text;
    }

    public static GeminiRequest create(String prompt) {
        GeminiRequest request = new GeminiRequest();
        request.contents = new ArrayList<>();

        Content content = new Content();
        content.parts = new ArrayList<>();

        Part part = new Part();
        part.text = prompt;
        content.parts.add(part);

        request.contents.add(content);
        return request;
    }
}


