package com.soonja.thought_diary.record.service;


import com.soonja.thought_diary.global.exception.BusinessException;
import com.soonja.thought_diary.global.exception.ErrorCode;
import com.soonja.thought_diary.record.dto.*;
import com.soonja.thought_diary.record.entity.ThoughtRecord;
import com.soonja.thought_diary.record.repository.RecordSpecs;
import com.soonja.thought_diary.record.repository.ThoughtRecordRepository;
import com.soonja.thought_diary.user.entity.User;
import com.soonja.thought_diary.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecordService {

    private final ThoughtRecordRepository recordRepository;
    private final UserRepository userRepository;
    private static final int DEFAULT_STATS_DAYS=30;
    private static final int MAX_STATS_DAYS=365;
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

    public RecordResponse get(Long userId, Long recordId){
        return RecordResponse.from(findMyRecord(userId, recordId));
    }

    private static final int MAX_PAGE_SIZE=50;
    public PageResponse<RecordSummaryResponse> getList(Long userId,RecordSearchCondition condition, int page, int size){
        if(page<0||size<1||size>MAX_PAGE_SIZE){
            throw new BusinessException(ErrorCode.INVALID_INPUT,
            "page는 0 이상, size는 1~%d 사이여야 합니다".formatted(MAX_PAGE_SIZE));
        }
        if(condition.isInvalidPeriod()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT,"시작 날짜는 종료 날짜보다 늦을 수 없습니다.");
        }
        //보낸 조건만 하나씩 붙이기
        Specification<ThoughtRecord> spec= RecordSpecs.ownedBy(userId);
        if(condition.from()!=null)spec = spec.and(RecordSpecs.recordedFrom(condition.from()));
        if(condition.to()!=null)spec = spec.and(RecordSpecs.recordedTo(condition.to()));
        if(condition.analyzed()!=null)spec=spec.and(RecordSpecs.analyzed(condition.analyzed()));

        PageRequest pageable=PageRequest.of(page,size, Sort.by(Sort.Direction.DESC,"recordedAt"));
        Page<RecordSummaryResponse> result=recordRepository.findAll(spec,pageable)
                .map(RecordSummaryResponse::from);
        return PageResponse.from(result);
    }
    public RecordStatsResponse getStats(Long userId, LocalDate from, LocalDate to){
        //기본값: 오늘까지 최근 30일
        LocalDate end=(to!=null)? to: LocalDate.now();
        LocalDate start=(from != null) ? from : end.minusDays(DEFAULT_STATS_DAYS-1);
        if(start.isAfter(end)){
            throw new BusinessException(ErrorCode.INVALID_INPUT,"시작 날짜는 종료 날짜보다 늦을 수 없습니다");
        }
        if(ChronoUnit.DAYS.between(start,end) >= MAX_STATS_DAYS){
            throw new BusinessException(ErrorCode.INVALID_INPUT,
                    "통계 기간은 최대 %d일까지 조회할 수 있습니다.".formatted(MAX_STATS_DAYS));
        }
        //필터에서 만든 조건 제사용
        Specification<ThoughtRecord> spec= RecordSpecs.ownedBy(userId)
                .and(RecordSpecs.recordedFrom(start))
                .and(RecordSpecs.recordedTo(end));
        List<ThoughtRecord> records=recordRepository.findAll(spec,Sort.by(Sort.Direction.ASC,"recordedAt"));
        return RecordStatsCalculator.calculate(start,end,records);
    }



    @Transactional
    public RecordResponse update(Long userId, Long recordId, RecordUpdateRequest request){
        ThoughtRecord record=findMyRecord(userId,recordId);
        record.update(request.recordedAt(),request.moodBefore(),
                request.title(),request.description(),
                request.emotions(),request.activities()
                );
        return RecordResponse.from(record);
    }

    @Transactional
    public RecordResponse analyze(Long userId, Long recordId, RecordAnalysisRequest request){
        ThoughtRecord record=findMyRecord(userId,recordId);
        record.analyze(request.negativeThought(),request.distortions(),
                request.evidence(),request.alternativeThought(),request.moodAfter());
        return RecordResponse.from(record);
    }


    @Transactional
    public void delete(Long userId, Long recordId){
        recordRepository.delete(findMyRecord(userId,recordId));
    }

    private ThoughtRecord findMyRecord(Long userId, Long recordId){
        return recordRepository.findByIdAndUserId(recordId,userId)
                .orElseThrow(()->new BusinessException(ErrorCode.RECORD_NOT_FOUND));
    }

}
