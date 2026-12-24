package com.soonja.thought_diary.auth.service;

import com.soonja.thought_diary.TestcontainersConfiguration;
import com.soonja.thought_diary.auth.dto.LoginRequest;
import com.soonja.thought_diary.auth.dto.LoginResponse;
import com.soonja.thought_diary.auth.dto.SignupRequest;
import com.soonja.thought_diary.auth.dto.SignupResponse;
import com.soonja.thought_diary.global.exception.BusinessException;
import com.soonja.thought_diary.global.exception.ErrorCode;
import com.soonja.thought_diary.user.entity.User;
import com.soonja.thought_diary.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("회원가입하면 저장되고 id, 이메일, 닉네임을 돌려준다")
    void signup_성공(){
        //given
        SignupRequest request= new SignupRequest("test@example.com","password123","순자");
        //when
        SignupResponse response=authService.signup(request);
        //then
        assertThat(response.id()).isNotNull();
        assertThat(response.email()).isEqualTo("test@example.com");
        assertThat(response.nickname()).isEqualTo("순자");

    }
    @Test
    @DisplayName("비밀번호는 평문이 아니라 암호화되어 저장된다")
    void signup_비밀번호암호화(){
        //given
        SignupRequest request=new SignupRequest("test@example.com","password123","순자");
        //when
        SignupResponse response=authService.signup(request);
        //then
        User saved=userRepository.findById(response.id()).orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo("password123");
        assertThat(passwordEncoder.matches("password123",saved.getPassword())).isTrue();
    }
    @Test
    @DisplayName("이미 가입된 이메일이면 DUPLICATE_EMAIL 예외가 난다")
    void signup_중복이메일(){
        //given
        authService.signup(new SignupRequest("test@example.com","password123","순자"));
        SignupRequest duplicate=new SignupRequest("test@example.com","otherpass1","다른 사람");

        //when&then
        assertThatThrownBy(()->authService.signup(duplicate))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.DUPLICATE_EMAIL);
    }

    @Test
    @DisplayName("로그인하면 사용자 id가 담긴 토큰을 발급한다")
    void login_성공(){
        //given
        SignupResponse user = authService.signup(new SignupRequest("test@example.com","password123","순자"));

        //when
        LoginResponse response=authService.login(new LoginRequest("test@example.com","password123"));

        //then
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isPositive();

        Jwt jwt=jwtDecoder.decode(response.accessToken());
        assertThat(jwt.getSubject()).isEqualTo(String.valueOf(user.id()));
    }

    @Test
    @DisplayName("비밀번호가 틀리면 INVALID_CREDENTIALS 예외가 난다")
    void login_비밀번호틀림(){
        //given
        authService.signup(new SignupRequest("test@example.com","password123","순자"));
        //when&then
        assertThatThrownBy(()->authService.login(new LoginRequest("test@example","wrongpass")))
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(ErrorCode.INVALID_CREDENTIALS);
    }

    @Test
    @DisplayName("가입하지 않은 이메일이면 INVALID_CREDENTIALS 예외가 난다")
    void login_없는이메일(){
        assertThatThrownBy(()->authService.login(new LoginRequest("none@example.com","password123")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_CREDENTIALS);
    }

    @Test
    @DisplayName("서명이 위조된 토큰은 검증에 실패한다")
    void token_위조(){
        //given
        authService.signup(new SignupRequest("test@example.com","password123","순자"));
        String token = authService.login(new LoginRequest("test@example.com","password123")).accessToken();
        String tampered=token.substring(0,token.length()-2)+"xx";
        //when&then
        assertThatThrownBy(()->jwtDecoder.decode(tampered))
                .isInstanceOf(JwtException.class);
    }

}