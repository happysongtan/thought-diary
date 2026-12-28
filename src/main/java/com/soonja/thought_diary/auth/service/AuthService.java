package com.soonja.thought_diary.auth.service;

import com.soonja.thought_diary.auth.dto.*;
import com.soonja.thought_diary.auth.entity.RefreshToken;
import com.soonja.thought_diary.auth.repository.RefreshTokenRepository;
import com.soonja.thought_diary.global.exception.BusinessException;
import com.soonja.thought_diary.global.exception.ErrorCode;
import com.soonja.thought_diary.global.security.JwtProperties;
import com.soonja.thought_diary.global.security.JwtTokenProvider;
import com.soonja.thought_diary.global.security.TokenHashUtils;
import com.soonja.thought_diary.user.entity.User;
import com.soonja.thought_diary.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final RefreshTokenRepository refreshTokenRepository;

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
    @Transactional //이제 DB에 저장하니까 쓰기 트랜잭션
    public LoginResponse login(LoginRequest request){
        //이메일이 없어도, 비밀번호가 틀려도 같은 에러
        User user=userRepository.findByEmail(request.email())
                .orElseThrow(()-> new BusinessException(ErrorCode.INVALID_CREDENTIALS));
        if(!passwordEncoder.matches(request.password(),user.getPassword())){
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
        return issueTokens(user);
    }

    @Transactional(noRollbackFor = BusinessException.class)
    public LoginResponse refresh(RefreshTokenRequest request){
        RefreshToken saved= refreshTokenRepository.findByTokenHash(TokenHashUtils.hash(request.refreshToken()))
                .orElseThrow(()-> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));
        if(saved.isExpired(LocalDateTime.now())){
            refreshTokenRepository.delete(saved);
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);

        }
        //Rotation: 사용한 토큰은 지우고 새로 발급
        User user=saved.getUser();
        refreshTokenRepository.delete(saved);
        return issueTokens(user);
    }
    @Transactional
    public void logout(RefreshTokenRequest request){
        refreshTokenRepository.findByTokenHash(TokenHashUtils.hash(request.refreshToken()))
                .ifPresent(refreshTokenRepository::delete);
    }
    private LoginResponse issueTokens(User user){
        String accessToken= jwtTokenProvider.createAccessToken(user.getId());

        String refreshToken= TokenHashUtils.generateToken();
        refreshTokenRepository.save(new RefreshToken(
                user,
                TokenHashUtils.hash(refreshToken),
                LocalDateTime.now().plusSeconds(jwtProperties.refreshExpirationSeconds())
        ));
        return LoginResponse.bearer(accessToken,jwtProperties.expirationSeconds(),
                refreshToken,jwtProperties.refreshExpirationSeconds());
    }



}
