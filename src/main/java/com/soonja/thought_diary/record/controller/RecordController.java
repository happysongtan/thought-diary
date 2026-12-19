package com.soonja.thought_diary.record.controller;

import com.soonja.thought_diary.global.response.ApiResponse;
import com.soonja.thought_diary.record.dto.*;
import com.soonja.thought_diary.record.service.RecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class RecordController {
    //TODO: 로그인 구현 후 인증된 사용자 id 로 교체
    private static final Long TEMP_USER_ID = 1L;

    private final RecordService recordService;

    @PostMapping
    public ResponseEntity<ApiResponse<RecordResponse>> create(@Valid @RequestBody RecordCreateRequest request) {
        RecordResponse response = recordService.create(TEMP_USER_ID, request);
        URI location = URI.create("/api/records/" + response.id());
        return ResponseEntity.created(location).body(ApiResponse.ok(response));

    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecordResponse>> get(@PathVariable Long id) {
        RecordResponse response = recordService.get(TEMP_USER_ID, id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }


    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<RecordSummaryResponse>>> getList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size){
        PageResponse<RecordSummaryResponse> response = recordService.getList(TEMP_USER_ID, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));

    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<RecordResponse>> update(@PathVariable Long id, @Valid @RequestBody RecordUpdateRequest request){
        return ResponseEntity.ok(ApiResponse.ok(recordService.update(TEMP_USER_ID,id,request)));
    }

    @PutMapping("/{id}/analysis")
    public ResponseEntity<ApiResponse<RecordResponse>>analyze(@PathVariable Long id, @Valid @RequestBody RecordAnalysisRequest request){
        return ResponseEntity.ok(ApiResponse.ok(recordService.analyze(TEMP_USER_ID,id,request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id){
        recordService.delete(TEMP_USER_ID,id);
        return ResponseEntity.ok(ApiResponse.ok());
    }

}
