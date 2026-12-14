package com.textrefiner.aiservice.client;

import com.textrefiner.aiservice.dto.gemini.GeminiRequest;
import com.textrefiner.aiservice.dto.gemini.GeminiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

// url 속성에 application.yml 에 적어둔 주소를 매핑해 줌
@FeignClient(name = "geminiClient", url = "${gemini.url}")
public interface GeminiClient {

    // API 키는 URL(로그/프록시에 남는다)이 아니라 헤더로 전달한다
    @PostMapping
    GeminiResponse generateContent(
            @RequestHeader("x-goog-api-key") String apiKey,
            @RequestBody GeminiRequest request
    );
}
