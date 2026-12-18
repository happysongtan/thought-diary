package com.soonja.thought_diary.record.service;

import com.soonja.thought_diary.TestcontainersConfiguration;
import com.soonja.thought_diary.global.config.JpaConfig;
import com.soonja.thought_diary.global.exception.BusinessException;
import com.soonja.thought_diary.global.exception.ErrorCode;
import com.soonja.thought_diary.option.Activity;
import com.soonja.thought_diary.option.CognitiveDistortion;
import com.soonja.thought_diary.option.Emotion;
import com.soonja.thought_diary.record.dto.PageResponse;
import com.soonja.thought_diary.record.dto.RecordCreateRequest;
import com.soonja.thought_diary.record.dto.RecordResponse;
import com.soonja.thought_diary.record.dto.RecordSummaryResponse;
import com.soonja.thought_diary.record.entity.ThoughtRecord;
import com.soonja.thought_diary.record.repository.ThoughtRecordRepository;
import com.soonja.thought_diary.user.entity.User;
import com.soonja.thought_diary.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@Transactional
class RecordServiceTest {

    @Autowired
    private RecordService recordService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ThoughtRecordRepository recordRepository;

    @Autowired
    private EntityManager em;

    private Long userId;

    @BeforeEach
    void setUp() {
        User user = userRepository.save(
                User.builder().email("test@example.com").password("pw").nickname("test").build()
        );
        userId = user.getId();
    }
    // 체크인만 채운 요청
    private RecordCreateRequest checkInOnly(){
        return new RecordCreateRequest(
                LocalDateTime.now(),2, Set.of(Emotion.ANXIOUS),Set.of(Activity.WORK),
                "팀 회의", "회의에서 말실수를 한 것 같다",
                null,null,null,null,null
        );
    }
    // 분석까지 채운 요청
    private RecordCreateRequest withAnalysis() {
        return new RecordCreateRequest(
                LocalDateTime.now(), 2, Set.of(Emotion.ANXIOUS, Emotion.GUILTY), Set.of(Activity.WORK),
                "팀 회의", "회의에서 말실수를 한 것 같다",
                "다들 나를 무능하다고 생각할 거야",
                Set.of(CognitiveDistortion.MIND_READING, CognitiveDistortion.CATASTROPHIZING),
                "실제로 그렇게 말한 사람은 없었다",
                "한 번 실수한다고 평가가 바뀌진 않는다",
                4
        );
    }
    //기록 날짜와 제목만 바꾼 체크인 요청(목록 정렬 확인용)
    public RecordCreateRequest recordedAt(LocalDateTime recordedAt, String title) {
        return new RecordCreateRequest(
                recordedAt,3,Set.of(Emotion.CALM),null,
                title,null,
                null,null,null,null,null
        );

    }

    @Test
    @DisplayName("체크인만 보내면 저장되고 analyzed는 false다")
    void create_체크인만() {
        // when
        RecordResponse response = recordService.create(userId, checkInOnly());

        // then
        assertThat(response.id()).isNotNull();
        assertThat(response.analyzed()).isFalse();
        assertThat(response.emotions()).containsExactly(Emotion.ANXIOUS);
        assertThat(response.activities()).containsExactly(Activity.WORK);
        assertThat(response.distortions()).isEmpty();
        assertThat(response.moodAfter()).isNull();
    }
    @Test
    @DisplayName("분석까지 보내면 저장되고 analyzed는 true다")
    void create_분석포함() {
        // when
        RecordResponse response = recordService.create(userId, withAnalysis());

        // then
        assertThat(response.analyzed()).isTrue();
        assertThat(response.distortions())
                .containsExactlyInAnyOrder(CognitiveDistortion.MIND_READING, CognitiveDistortion.CATASTROPHIZING);
        assertThat(response.moodAfter()).isEqualTo(4);
    }


    @Test
    @DisplayName("분석 필드가 있는데 moodAfter가 없으면 INVALID_ANALYSIS 예외가 난다")
    void create_분석불완전() {
        // given: 생각은 적었지만 작성 후 기분이 없음
        RecordCreateRequest request = new RecordCreateRequest(
                LocalDateTime.now(), 2, Set.of(Emotion.ANXIOUS), null,
                null, null,
                "다들 나를 무능하다고 생각할 거야", null, null, null, null
        );

        // when & then
        assertThatThrownBy(() -> recordService.create(userId, request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_ANALYSIS);
    }

    @Test
    @DisplayName("없는 회원 id로 요청하면 USER_NOT_FOUND 예외가 난다")
    void create_없는회원() {
        // when & then
        assertThatThrownBy(() -> recordService.create(999L, checkInOnly()))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.USER_NOT_FOUND);
    }

    @Test
    @DisplayName("저장한 일기를 DB에서 다시 꺼내도 값이 그대로다")
    void create_DB저장확인() {
        // given
        RecordResponse response = recordService.create(userId, withAnalysis());

        // JPA가 기억하고 있는 값을 비우고, DB에서 진짜로 다시 읽게 함
        em.flush();
        em.clear();

        // when
        ThoughtRecord found = recordRepository.findById(response.id()).orElseThrow();

        // then
        assertThat(found.getUser().getId()).isEqualTo(userId);
        assertThat(found.getEmotions()).containsExactlyInAnyOrder(Emotion.ANXIOUS, Emotion.GUILTY);
        assertThat(found.getActivities()).containsExactly(Activity.WORK);
        assertThat(found.getDistortions()).hasSize(2);
        assertThat(found.getNegativeThought()).isEqualTo("다들 나를 무능하다고 생각할 거야");
        assertThat(found.getCreatedAt()).isNotNull();
    }
    @Test
    @DisplayName("내 일기를 조회하면 저장한 내용이 그대로 나온다")
    void get_내일기(){
        //given
        RecordResponse saved=recordService.create(userId,withAnalysis());
        //when
        RecordResponse found=recordService.get(userId,saved.id());
        //then
        assertThat(found).isEqualTo(saved);
        assertThat(found.title()).isEqualTo("팀 회의");
        assertThat(found.analyzed()).isTrue();
    }
    @Test
    @DisplayName("없는 일기를 조회하면 RECORD_NOT_FOUND 예외가 난다")
    void get_없는일기(){
        assertThatThrownBy(() -> recordService.get(userId,999L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RECORD_NOT_FOUND);
    }
    @Test
    @DisplayName("다른 회원의 일기를 조회하면 RECORD_NOT_FOUND 예외가 난다")
    void get_남의일기(){
        //given
        User user=userRepository.save(
                User.builder().email("other@example.com").password("pw").nickname("다른사람").build());

        RecordResponse other=recordService.create(user.getId(),checkInOnly());
        //when & then
        assertThatThrownBy(() -> recordService.get(userId,other.id()))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RECORD_NOT_FOUND);
    }

    @Test
    @DisplayName("목록은 기록 날짜 최신순으로 나온다")
    void getList_최신순(){
        //given: 일부러 날짜 순서를 섞어서 저장
        LocalDateTime now= LocalDateTime.now();
        recordService.create(userId,recordedAt(now.minusDays(3),"3일전"));
        recordService.create(userId,recordedAt(now.minusDays(1),"1일전"));
        recordService.create(userId,recordedAt(now.minusDays(2),"2일전"));

        //when
        PageResponse<RecordSummaryResponse> result=recordService.getList(userId,0,20);

        //then
        assertThat(result.content())
                .extracting(RecordSummaryResponse::title)
                .containsExactly("1일전","2일전","3일전");


    }

    @Test
    @DisplayName("다른 회원의 일기는 내 목록에 나오지 않는다")
    void getList_남의일기제외(){
        //given
        User other=userRepository.save(
                User.builder().email("other@example.com").password("pw").nickname("다른사람").build()
        );
        recordService.create(other.getId(),recordedAt(LocalDateTime.now(),"남의 일기"));
        recordService.create(userId,recordedAt(LocalDateTime.now(),"내일기"));

        //when
        PageResponse<RecordSummaryResponse> result=recordService.getList(userId,0,20);

        //then
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.content()).extracting(RecordSummaryResponse::title).containsExactly("내일기");


    }
    @Test
    @DisplayName("size만큼만 오고, 남은 일기가 있으면 hasNext는 true다")
    void getList_페이지나누기(){
        //given
        LocalDateTime now=LocalDateTime.now();
        for(int i=1;i<=3;i++){
            recordService.create(userId,recordedAt(now.minusDays(i),i+"일전"));
        }

        //when
        PageResponse<RecordSummaryResponse> first=recordService.getList(userId,0,2);
        PageResponse<RecordSummaryResponse> second=recordService.getList(userId,1,2);
        //then
        assertThat(first.content()).hasSize(2);
        assertThat(first.hasNext()).isTrue();
        assertThat(first.totalElements()).isEqualTo(3);

        assertThat(second.content()).hasSize(1);
        assertThat(second.hasNext()).isFalse();

    }

    @Test
    @DisplayName("size가 50을 넘거나 page가 음수면 INVALID_INPUT 예외가 난다")
    void getList_잘못된페이지(){
        assertThatThrownBy(() -> recordService.getList(userId,-1,50))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_INPUT);

        assertThatThrownBy(()->recordService.getList(userId,-1,20))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_INPUT);
    }

}