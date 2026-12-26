package com.soonja.thought_diary.global.exception;

import com.soonja.thought_diary.global.config.SecurityConfig;
import com.soonja.thought_diary.global.response.ApiResponse;
import com.soonja.thought_diary.global.security.JwtConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GlobalExceptionHandlerTest.TestController.class)
@Import({GlobalExceptionHandlerTest.TestController.class, SecurityConfig.class, ApiAuthenticationEntryPoint.class, ApiAccessDeniedHandler.class, JwtConfig.class})
@ActiveProfiles("test")
@WithMockUser
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("성공하면 success=true, data에 값이 담김")
    void ok() throws Exception {
        // when
        ResultActions result= mockMvc.perform(get("/test/ok"));
        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("hello"))
                .andExpect(jsonPath("$.error").value(nullValue()));

    }
    @Test
    @DisplayName("BusinessException은 ErrorCode의 상태코드와 메시지로 응답한다")
    void businessException() throws Exception {
        // when
        ResultActions result = mockMvc.perform(get("/test/business"));

        // then
        result.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data").value(nullValue()))
                .andExpect(jsonPath("$.error.code").value("RECORD_NOT_FOUND"))
                .andExpect(jsonPath("$.error.message").value("기록을 찾을 수 없습니다."))
                .andExpect(jsonPath("$.error.fields").doesNotExist());
    }

    @Test
    @DisplayName("@Valid 검증에 실패하면 400과 필드별 에러를 응답한다")
    void validationException() throws Exception {
        // given
        String body = """
                { "title": "", "mood": 11 }
                """;

        // when
        ResultActions result = mockMvc.perform(post("/test/valid")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.error.fields", hasSize(2)))
                .andExpect(jsonPath("$.error.fields[*].field", containsInAnyOrder("title", "mood")));
    }

    @Test
    @DisplayName("JSON 형식이 잘못되면 400으로 응답한다")
    void notReadableException() throws Exception {
        // given
        String brokenJson = "{ \"title\": ";

        // when
        ResultActions result = mockMvc.perform(post("/test/valid")
                .contentType(MediaType.APPLICATION_JSON)
                .content(brokenJson));

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"));
    }

    @Test
    @DisplayName("경로 변수 타입이 맞지 않으면 400으로 응답한다")
    void typeMismatchException() throws Exception {
        // when
        ResultActions result = mockMvc.perform(get("/test/type/abc"));

        // then
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.error.message").value("'id' 값의 형식이 올바르지 않습니다."));
    }

    @Test
    @DisplayName("지원하지 않는 HTTP 메서드면 405로 응답한다")
    void methodNotSupportedException() throws Exception {
        // when
        ResultActions result = mockMvc.perform(post("/test/ok"));

        // then
        result.andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    @DisplayName("없는 URL이면 404로 응답한다")
    void noResourceFoundException() throws Exception {
        // when
        ResultActions result = mockMvc.perform(get("/no-such-path"));

        // then
        result.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    @DisplayName("예상하지 못한 예외는 500으로 응답하고 내부 메시지를 노출하지 않는다")
    void unexpectedException() throws Exception {
        // when
        ResultActions result = mockMvc.perform(get("/test/error"));

        // then
        result.andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error.code").value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.error.message").value("서버 내부 오류가 발생했습니다."));
    }

    // ===== 테스트 전용 컨트롤러 =====

    @RestController
    static class TestController {

        @GetMapping("/test/ok")
        ApiResponse<String> ok() {
            return ApiResponse.ok("hello");
        }

        @GetMapping("/test/business")
        ApiResponse<Void> business() {
            throw new BusinessException(ErrorCode.RECORD_NOT_FOUND);
        }

        @PostMapping("/test/valid")
        ApiResponse<String> valid(@Valid @RequestBody TestRequest request) {
            return ApiResponse.ok("valid");
        }

        @GetMapping("/test/type/{id}")
        ApiResponse<Long> type(@PathVariable Long id) {
            return ApiResponse.ok(id);
        }

        @GetMapping("/test/error")
        ApiResponse<Void> error() {
            throw new IllegalStateException("내부 정보가 담긴 메시지");
        }
    }

    record TestRequest(
            @NotBlank String title,
            @Min(0) @Max(10) Integer mood
    ) {
    }
}
