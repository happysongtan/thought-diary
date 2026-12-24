package com.soonja.thought_diary.auth.service;

import com.soonja.thought_diary.auth.dto.LoginRequest;
import com.soonja.thought_diary.auth.dto.LoginResponse;
import com.soonja.thought_diary.auth.dto.SignupRequest;
import com.soonja.thought_diary.auth.dto.SignupResponse;
import com.soonja.thought_diary.global.exception.BusinessException;
import com.soonja.thought_diary.global.exception.ErrorCode;
import com.soonja.thought_diary.global.security.JwtProperties;
import com.soonja.thought_diary.global.security.JwtTokenProvider;
import com.soonja.thought_diary.user.entity.User;
import com.soonja.thought_diary.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;

    @Transactional
    public SignupResponse signup(SignupRequest request){
        //1. 이메일 중복 확인
        if(userRepository.existsByEmail(request.email())){
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }
        //2. 비밀번호 암호화 후 저장
        User user= User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .nickname(request.nickname())
                .build();
        return SignupResponse.from(userRepository.save(user));
    }

    public LoginResponse login(LoginRequest request){
        //이메일이 없어도, 비밀번호가 틀려도 같은 에러
        User user=userRepository.findByEmail(request.email())
                .orElseThrow(()-> new BusinessException(ErrorCode.INVALID_CREDENTIALS));
        if(!passwordEncoder.matches(request.password(),user.getPassword())){
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
        String accessToken=jwtTokenProvider.createAccessToken(user.getId());
        return LoginResponse.bearer(accessToken,jwtProperties.expirationSeconds());
    }



}
