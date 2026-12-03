package com.feedbridge.api.ai.service;

import com.feedbridge.api.ai.dto.AiChatRequest;
import com.feedbridge.api.ai.dto.AiChatResponse;
import com.feedbridge.api.auth.entity.Account;
import com.feedbridge.api.auth.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
public class AiChatService {


    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(90);

    private final AccountRepository accountRepository;
    private final RestClient aiClient;

    public AiChatService(
            AccountRepository accountRepository,
            @Value("${feedbridge.ai.base-url}") String aiBaseUrl
    ) {
        this.accountRepository = accountRepository;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(CONNECT_TIMEOUT);
        requestFactory.setReadTimeout(READ_TIMEOUT);
        this.aiClient = RestClient.builder()
                .baseUrl(aiBaseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public java.util.Map<String, Object> forecast(String loginId) {
        return forecastRequest(loginId, false);
    }
    public java.util.Map<String, Object> refreshForecast(String loginId) {
        return forecastRequest(loginId, true);
    }
    private java.util.Map<String, Object> forecastRequest(String loginId, boolean refresh) {
        Account account = accountRepository.findByLoginId(loginId)
                .orElseThrow(() -> new ResponseStatusException(FORBIDDEN, "계정을 찾을 수 없습니다."));
        if (account.getBusiness() == null) throw new ResponseStatusException(FORBIDDEN, "사업자 계정만 조회할 수 있습니다.");
        try {
            return (refresh ? aiClient.post() : aiClient.get()).uri("/api/forecast/business/{id}" + (refresh ? "/refresh" : ""), account.getBusiness().getBusinessId())
                    .retrieve().body(new org.springframework.core.ParameterizedTypeReference<java.util.Map<String, Object>>() {});
        } catch (RestClientException exception) {
            throw new ResponseStatusException(BAD_GATEWAY, "AI 예측 서버에 연결하지 못했습니다.", exception);
        }
    }
    public AiChatResponse ask(String loginId, AiChatRequest request) {
        Account account = accountRepository.findByLoginId(loginId)
                .orElseThrow(() -> new ResponseStatusException(FORBIDDEN, "로그인 계정을 찾을 수 없습니다."));

        if (account.getBusiness() == null) {
            throw new ResponseStatusException(FORBIDDEN, "사업자 계정만 AI 운영 도우미를 사용할 수 있습니다.");
        }

        try {
            AiChatResponse response = aiClient.post()
                    .uri("/api/chat/business/{businessId}", account.getBusiness().getBusinessId())
                    .contentType(MediaType.APPLICATION_JSON)
                    // FastAPI ChatRequest 스키마와 정확히 같은 JSON 본문을 보낸다.
                    .body("{\"question\":\"" + request.question()
                            .replace("\\", "\\\\")
                            .replace("\"", "\\\"")
                            .replace("\r", "\\r")
                            .replace("\n", "\\n") + "\"" +
                            (request.intentCode() == null ? "" : ",\"intent_code\":\"" + request.intentCode()
                                    .replace("\\", "\\\\").replace("\"", "\\\"") + "\"") + "}")
                    .retrieve()
                    .body(AiChatResponse.class);

            if (response == null || response.answer() == null || response.answer().isBlank()) {
                throw new ResponseStatusException(BAD_GATEWAY, "AI 도우미가 빈 응답을 반환했습니다.");
            }

            return response;
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (HttpStatusCodeException exception) {
            throw new ResponseStatusException(
                    BAD_GATEWAY,
                    "AI 서버 응답 오류 (HTTP " + exception.getStatusCode().value() + "): " + exception.getResponseBodyAsString(),
                    exception
            );
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    BAD_GATEWAY,
                    "AI 도우미 서버에 연결하지 못했습니다. FastAPI와 Ollama 실행 상태를 확인하세요.",
                    exception
            );
        }
    }
}
