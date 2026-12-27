package com.soonja.thought_diary.option.controller;

import com.soonja.thought_diary.global.config.SecurityConfig;
import com.soonja.thought_diary.global.exception.ApiAccessDeniedHandler;
import com.soonja.thought_diary.global.exception.ApiAuthenticationEntryPoint;
import com.soonja.thought_diary.global.security.JwtConfig;
import com.soonja.thought_diary.option.Activity;
import com.soonja.thought_diary.option.CognitiveDistortion;
import com.soonja.thought_diary.option.Emotion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OptionController.class)
@Import({SecurityConfig.class, ApiAuthenticationEntryPoint.class, ApiAccessDeniedHandler.class, JwtConfig.class})
@ActiveProfiles("test")
class OptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("감정, 활동, 인지 왜곡 선택지를 enum 개수만큼 모두 내려준다")
    void getOptions() throws Exception{
        //when
        ResultActions result= mockMvc.perform(get("/api/options"));
        //then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.emotions",hasSize(Emotion.values().length)))
                .andExpect(jsonPath("$.data.activities",hasSize(Activity.values().length)))
                .andExpect(jsonPath("$.data.distortions",hasSize(CognitiveDistortion.values().length)));
    }
    @Test
    @DisplayName("각 선택지는 code와 한글 label을 가진다")
    void getOptuons_항목형식()throws Exception{
        //when
        ResultActions result=mockMvc.perform(get("/api/options"));
        //then
        result.andExpect(jsonPath("$.data.emotions[0].code").value("ANXIOUS"))
                .andExpect(jsonPath("$.data.emotions[0].label").value("불안함"))
                .andExpect(jsonPath("$.data.emotions[0].category").value("NEGATIVE"))
                .andExpect(jsonPath("$.data.distortions[0].example").value("이번에 실수하면 다 끝장이야."));

    }
}