package com.soonja.thought_diary.auth.dto;

import com.soonja.thought_diary.user.entity.User;

public record SignupResponse(Long id, String email, String nickname) {
    public static SignupResponse from (User user){
        return new SignupResponse(user.getId(), user.getEmail(), user.getNickname());
    }
}
