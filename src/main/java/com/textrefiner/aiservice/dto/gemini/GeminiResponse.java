package com.textrefiner.aiservice.dto.gemini;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GeminiResponse {
    private List<Candidate> candidates;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Candidate {
        private Content content;
        private String finishReason;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Content {
        private List<Part> parts;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Part {
        private String text;
    }

    /**
     * 첫 번째 후보의 텍스트. 후보가 없거나(차단 등), 정상 종료(STOP)가 아니거나, 텍스트가 없으면 null.
     * 오류 문구를 정상 결과처럼 돌려주지 않는다.
     */
    public String extractText() {
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }
        Candidate candidate = candidates.get(0);
        if (candidate == null || (candidate.getFinishReason() != null && !"STOP".equals(candidate.getFinishReason()))) {
            return null;
        }
        if (candidate.getContent() == null || candidate.getContent().getParts() == null) {
            return null;
        }
        String text = candidate.getContent().getParts().stream()
                .map(part -> part == null ? null : part.getText())
                .filter(Objects::nonNull)
                .collect(Collectors.joining());
        return text.isBlank() ? null : text;
    }
}
