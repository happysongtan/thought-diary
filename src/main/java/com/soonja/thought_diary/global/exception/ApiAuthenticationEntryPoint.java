package com.soonja.thought_diary.global.exception;

import tools.jackson.databind.json.JsonMapper;
import com.soonja.thought_diary.global.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class ApiAuthenticationEntryPoint implements AuthenticationEntryPoint {
    private final JsonMapper jsonMapper;
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response
    , AuthenticationException authException)throws IOException {
        //토큰이 있는데 잘못된 경우 vs 아예 없는 경우
        ErrorCode errorCode= (authException instanceof OAuth2AuthenticationException)
                ?ErrorCode.INVALID_TOKEN
                :ErrorCode.UNAUTHORIZED;
        response.setStatus(errorCode.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(jsonMapper.writeValueAsString(ApiResponse.fail(errorCode)));

    }

}
