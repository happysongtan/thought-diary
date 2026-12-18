package com.soonja.thought_diary.record.service;


import com.soonja.thought_diary.global.exception.BusinessException;
import com.soonja.thought_diary.global.exception.ErrorCode;
import com.soonja.thought_diary.record.dto.PageResponse;
import com.soonja.thought_diary.record.dto.RecordCreateRequest;
import com.soonja.thought_diary.record.dto.RecordResponse;
import com.soonja.thought_diary.record.dto.RecordSummaryResponse;
import com.soonja.thought_diary.record.entity.ThoughtRecord;
import com.soonja.thought_diary.record.repository.ThoughtRecordRepository;
import com.soonja.thought_diary.user.entity.User;
import com.soonja.thought_diary.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecordService {

    private final ThoughtRecordRepository recordRepository;
    private final UserRepository userRepository;

    @Transactional
    public RecordResponse create(Long userId, RecordCreateRequest request)
    {
        //1. 회원 확인
        User user = userRepository.findById(userId)
                .orElseThrow(()->new BusinessException(ErrorCode.USER_NOT_FOUND));
        //2. 분석 검증 규칙: 분석 필드가 하나라도 있으면 생각과 작성 후 기분은 필수
        if(request.hasAnalysis()&&!request.isAnalysisComplete()){
            throw new BusinessException(ErrorCode.INVALID_ANALYSIS);
        }
        //3. 저장
        ThoughtRecord saved= recordRepository.save(request.toEntity(user));

        //4.트랜잭션 안에서 응답 DTO로 변환(LazyInitializationException 방지)
        return RecordResponse.from(saved);
    }

    public RecordResponse get(Long userId,Long recordId){
        ThoughtRecord record = recordRepository.findByIdAndUserId(recordId,userId)
                .orElseThrow(()->new BusinessException(ErrorCode.RECORD_NOT_FOUND));
        return RecordResponse.from(record);
    }

    private static final int MAX_PAGE_SIZE=50;
    public PageResponse<RecordSummaryResponse> getList(Long userId, int page, int size){
        if(page<0||size<1||size>MAX_PAGE_SIZE){
            throw new BusinessException(ErrorCode.INVALID_INPUT,
            "page는 0 이상, size는 1~%d 사이여야 합니다".formatted(MAX_PAGE_SIZE));
        }
        Page<RecordSummaryResponse> result=recordRepository
                .findByUserIdOrderByRecordedAtDesc(userId, PageRequest.of(page,size))
                .map(RecordSummaryResponse::from);
        return PageResponse.from(result);
    }

}
