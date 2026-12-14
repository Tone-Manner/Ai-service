package com.textrefiner.aiservice.dto.gemini;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter @Builder
public class GeminiRequest {
    private Content systemInstruction; // 개발자 지시문 (사용자 입력과 분리)
    private List<Content> contents;
    private GenerationConfig generationConfig;

    @Getter @Builder
    public static class Content {
        private List<Part> parts;
    }

    @Getter @Builder
    public static class Part {
        private String text; // 여기에 진짜 다듬을 텍스트가 들어감!
    }

    @Getter @Builder
    public static class GenerationConfig {
        private String responseMimeType;
        private Schema responseSchema;
        private Integer maxOutputTokens;
        private ThinkingConfig thinkingConfig;
    }

    @Getter @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Schema {
        private String type;
        private Schema items;
        private Integer minItems;
        private Integer maxItems;
    }

    @Getter @Builder
    public static class ThinkingConfig {
        private int thinkingBudget;
    }
}
