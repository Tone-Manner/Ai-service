package com.textrefiner.aiservice.exception;

/** Gemini가 사용할 수 없는 응답(빈 응답, 차단, 5문장이 아님)을 돌려줬을 때 발생한다. */
public class AiGenerationException extends RuntimeException {
    public AiGenerationException() {
        super("AI가 올바른 결과를 만들지 못했습니다. 문장을 바꾸거나 잠시 후 다시 시도해주세요.");
    }
}
