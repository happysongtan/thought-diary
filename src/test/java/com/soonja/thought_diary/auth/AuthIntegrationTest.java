package com.soonja.thought_diary.auth;

import com.soonja.thought_diary.TestcontainersConfiguration;
import com.soonja.thought_diary.auth.dto.LoginRequest;
import com.soonja.thought_diary.auth.dto.SignupRequest;
import com.soonja.thought_diary.auth.service.AuthService;
import com.soonja.thought_diary.option.Emotion;
import com.soonja.thought_diary.record.dto.RecordCreateRequest;
import com.soonja.thought_diary.record.dto.RecordResponse;
import com.soonja.thought_diary.record.service.RecordService;
import com.soonja.thought_diary.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@Transactional
public class AuthIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @Autowired
    private RecordService recordService;

    @Test
    @DisplayName("토큰 없이 일기 API를 호출하면 401 UNAUTHORIZED")
    void 토큰없음()throws Exception{
        mockMvc.perform(get("/api/records"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("잘못된 토큰으로 호출하면 401 INVALID_TOKEN")
    void 잘못된토큰()throws Exception{
        mockMvc.perform(get("/api/records").header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("INVALID_TOKEN"));
    }

    @Test
    @DisplayName("로그인해서 받은 토큰으로 내 일기 목록을 조회할 수 있다")
    void 정상토큰() throws Exception {
        //given
        String accessToken = signupAndLogin("me@example.com");
        //when&then
        mockMvc.perform(get("/api/records").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

    }

    @Test
    @DisplayName("다른 사람의 토큰으로는 내 일기를 조회할 수 없다(404)")
    void 남의일기()throws Exception{
        //given:A가 일기를 작성
        authService.signup(new SignupRequest("a@example.com","password123","A"));
        Long aId=userIdOf("a@example.com");
        RecordResponse record = recordService.create(aId,new RecordCreateRequest(
                LocalDateTime.now(),3, Set.of(Emotion.CALM),null,"A의 일기", null,null
                ,null,null,null,null
        ));

        //B로 로그인
        String bToken=signupAndLogin("b@example.com");
        //when&then
        mockMvc.perform(get("/api/records/"+record.id()).header("Authorization", "Bearer " + bToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("RECORD_NOT_FOUND"));
    }

    private String signupAndLogin(String email){
        authService.signup(new SignupRequest(email,"password123","닉네임"));
        return authService.login(new LoginRequest(email,"password123")).accessToken();
    }

    @Autowired
    private UserRepository userRepository;

    private Long userIdOf(String email){
        return userRepository.findByEmail(email).orElseThrow().getId();
    }


}
