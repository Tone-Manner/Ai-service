package com.textrefiner.aiservice.client;

import com.sun.net.httpserver.HttpServer;
import com.textrefiner.aiservice.service.AiTextService;
import feign.FeignException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** 실제 Feign 클라이언트가 보내는 HTTP 요청을 로컬 가짜 서버로 확인한다. */
@SpringBootTest(properties = {"eureka.client.enabled=false", "gemini.api-key=header-test-key"})
class GeminiClientHttpTest {

    private static final List<String> REQUEST_URIS = new CopyOnWriteArrayList<>();
    private static final List<String> KEY_HEADERS = new CopyOnWriteArrayList<>();
    private static final HttpServer SERVER = startServer();

    @Autowired
    private AiTextService service;

    private static HttpServer startServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", exchange -> {
                REQUEST_URIS.add(exchange.getRequestURI().toString());
                KEY_HEADERS.add(exchange.getRequestHeaders().getFirst("x-goog-api-key"));
                exchange.getRequestBody().readAllBytes();
                exchange.sendResponseHeaders(503, -1);
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @DynamicPropertySource
    static void geminiUrl(DynamicPropertyRegistry registry) {
        registry.add("gemini.url", () -> "http://127.0.0.1:" + SERVER.getAddress().getPort() + "/generate");
    }

    @AfterAll
    static void stopServer() {
        SERVER.stop(0);
    }

    @Test
    @DisplayName("키는 URL이 아닌 x-goog-api-key 헤더로 가고, 503은 1회만 재시도한 뒤 오류를 전달한다")
    void sendsKeyAsHeaderAndRetries503Once() {
        assertThatThrownBy(() -> service.refineText("안녕하세요", "친구")).isInstanceOf(FeignException.class);

        assertThat(REQUEST_URIS).containsExactly("/generate", "/generate");
        assertThat(KEY_HEADERS).containsExactly("header-test-key", "header-test-key");
    }
}
