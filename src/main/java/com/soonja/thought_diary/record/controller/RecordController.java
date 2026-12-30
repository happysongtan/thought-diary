package com.soonja.thought_diary.record.controller;

import com.soonja.thought_diary.global.response.ApiResponse;
import com.soonja.thought_diary.record.dto.*;
import com.soonja.thought_diary.record.service.RecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class RecordController {
    //TODO: 로그인 구현 후 인증된 사용자 id 로 교체


    private final RecordService recordService;

    @PostMapping
    public ResponseEntity<ApiResponse<RecordResponse>> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RecordCreateRequest request) {
        RecordResponse response = recordService.create(userId(jwt), request);
        URI location = URI.create("/api/records/" + response.id());
        return ResponseEntity.created(location).body(ApiResponse.ok(response));

    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecordResponse>> get(@AuthenticationPrincipal Jwt jwt,@PathVariable Long id) {
        RecordResponse response = recordService.get(userId(jwt), id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<RecordStatsResponse>> getStats(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate from,
            @RequestParam(required = false) @DateTimeFormat (iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.ok(recordService.getStats(userId(jwt),from,to)));
    }


    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<RecordSummaryResponse>>> getList(
            @AuthenticationPrincipal Jwt jwt,
            @ModelAttribute RecordSearchCondition condition,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size){
        return ResponseEntity.ok(ApiResponse.ok(recordService.getList(userId(jwt),condition,page,size)));

    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<RecordResponse>> update(@AuthenticationPrincipal Jwt jwt,@PathVariable Long id, @Valid @RequestBody RecordUpdateRequest request){
        return ResponseEntity.ok(ApiResponse.ok(recordService.update(userId(jwt),id,request)));
    }

    @PutMapping("/{id}/analysis")
    public ResponseEntity<ApiResponse<RecordResponse>>analyze(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id, @Valid @RequestBody RecordAnalysisRequest request){
        return ResponseEntity.ok(ApiResponse.ok(recordService.analyze(userId(jwt),id,request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@AuthenticationPrincipal Jwt jwt,@PathVariable Long id){
        recordService.delete(userId(jwt),id);
        return ResponseEntity.ok(ApiResponse.ok());
    }
    //토큰의 subject(3단계에서 넣은 사용자 id)를 꺼냄
    private Long userId(Jwt jwt){
        return Long.parseLong(jwt.getSubject());
    }
}
