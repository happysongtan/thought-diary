package com.soonja.thought_diary.option.controller;

import com.soonja.thought_diary.global.response.ApiResponse;
import com.soonja.thought_diary.option.dto.OptionsResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/options")
public class OptionController {
    //enum은 실행 중에 바꾸지ㅣ 않으니 한번만 만들어 두고 재사용
    private static final OptionsResponse OPTIONS=OptionsResponse.create();
    @GetMapping
    public ResponseEntity<ApiResponse<OptionsResponse>> getOptions() {
        return ResponseEntity.ok(ApiResponse.ok(OPTIONS));
    }
}
