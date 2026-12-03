package com.feedbridge.api.ai.controller;

import com.feedbridge.api.ai.dto.AiChatResponse;
import com.feedbridge.api.ai.service.AiChatService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AiChatRestControllerTest {

    @Test
    void businessSessionIsForwardedAndAnswerIsReturned() throws Exception {
        AiChatService service = mock(AiChatService.class);
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("biz001");
        when(service.ask(eq("biz001"), any()))
                .thenReturn(new AiChatResponse("사업자 범위 답변"));

        MockMvc mvc = MockMvcBuilders
                .standaloneSetup(new AiChatRestController(service))
                .build();

        mvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"이번 주 우선 공급 대상은?\"}")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"answer\":\"사업자 범위 답변\"}"));
    }

    @Test
    void blankQuestionIsRejected() throws Exception {
        MockMvc mvc = MockMvcBuilders
                .standaloneSetup(new AiChatRestController(mock(AiChatService.class)))
                .build();

        mvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"\"}")
                        .principal(mock(Authentication.class)))
                .andExpect(status().isBadRequest());
    }
}
