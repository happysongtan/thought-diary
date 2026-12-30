package com.soonja.thought_diary.record.service;

import com.soonja.thought_diary.TestcontainersConfiguration;
import com.soonja.thought_diary.global.exception.BusinessException;
import com.soonja.thought_diary.global.exception.ErrorCode;
import com.soonja.thought_diary.option.Activity;
import com.soonja.thought_diary.option.CognitiveDistortion;
import com.soonja.thought_diary.option.Emotion;
import com.soonja.thought_diary.record.dto.*;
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
        PageResponse<RecordSummaryResponse> result=recordService.getList(userId,noCondition(),0,20);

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
        PageResponse<RecordSummaryResponse> result=recordService.getList(userId,noCondition(),0,20);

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
        PageResponse<RecordSummaryResponse> first=recordService.getList(userId,noCondition(),0,2);
        PageResponse<RecordSummaryResponse> second=recordService.getList(userId,noCondition(),1,2);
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
        assertThatThrownBy(() -> recordService.getList(userId,noCondition(),0,51))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_INPUT);

        assertThatThrownBy(()->recordService.getList(userId,noCondition(),-1,20))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_INPUT);
    }
    @Test
    @DisplayName("보낸 필드만 바뀌고, 보내지 않은 필드는 그대로다")
    void update_부분수정(){
        //given
        RecordResponse saved=recordService.create(userId,withAnalysis());
        RecordUpdateRequest request=new RecordUpdateRequest(
                null,5,null,null,"수정된 제목",null
        );

        //when
        recordService.update(userId,saved.id(),request);
        em.flush();
        em.clear();

        //then
        ThoughtRecord found = recordRepository.findById(saved.id()).orElseThrow();
        assertThat(found.getTitle()).isEqualTo("수정된 제목");
        assertThat(found.getMoodBefore()).isEqualTo(5);
        assertThat(found.getDescription()).isEqualTo("회의에서 말실수를 한 것 같다");
        assertThat(found.getEmotions()).containsExactlyInAnyOrder(Emotion.ANXIOUS,Emotion.GUILTY);
        //기록 수정이 분석 결과(작성 후 기분)를 건드리지 않는다.
        assertThat(found.getMoodAfter()).isEqualTo(4);
        assertThat(found.isAnalyzed()).isTrue();

    }
    @Test
    @DisplayName("감정을 보내면 기존 감정이 새 감정으로 교체된다")
    void update_감정교체(){
        //given
        RecordResponse saved=recordService.create(userId,withAnalysis());
        RecordUpdateRequest request=new RecordUpdateRequest(
                null,null,Set.of(Emotion.CALM),null,null,null
        );
        //when
        recordService.update(userId,saved.id(),request);
        em.flush();
        em.clear();
        //then
        ThoughtRecord found = recordRepository.findById(saved.id()).orElseThrow();
        assertThat(found.getEmotions()).containsExactly(Emotion.CALM);

    }
    @Test
    @DisplayName("다른 회원의 일기를 수정하면 RECORD_NOT_FOUND 예외가 난다")
    void update_남의일기(){
        //given
        RecordResponse other=recordService.create(otherUserId(),checkInOnly());
        RecordUpdateRequest request=new RecordUpdateRequest(
                null,null,null,null,"몰래 수정",null
        );
        //when&then
        assertThatThrownBy(()-> recordService.update(userId,other.id(),request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RECORD_NOT_FOUND);
    }
    @Test
    @DisplayName("체크인만 한 일기에 분석을 추가하면 analyzed가 true가 된다")
    void analyze_분석추가(){
        //given
        RecordResponse saved=recordService.create(userId,checkInOnly());
        RecordAnalysisRequest request=new RecordAnalysisRequest(
                "다들 나를 무능하다고 생각할 거야",
                Set.of(CognitiveDistortion.MIND_READING),
                "실제로 그렇게 말한 사람은 없었다",
                "한 번 실수한다고 평가가 바뀌진 않는다",
                4
        );
        //when
        recordService.analyze(userId,saved.id(),request);
        em.flush();
        em.clear();
        //then
        ThoughtRecord found=recordRepository.findById(saved.id()).orElseThrow();
        assertThat(found.isAnalyzed()).isTrue();
        assertThat(found.getDistortions()).containsExactly(CognitiveDistortion.MIND_READING);
        assertThat(found.getMoodAfter()).isEqualTo(4);
        //분석이 기록 내영(직성 전 기분, 제목)를 건드리지 않는다
        assertThat(found.getMoodBefore()).isEqualTo(2);
        assertThat(found.getTitle()).isEqualTo("팀 회의");
    }

    @Test
    @DisplayName("다시 분석하면 이전 분석이 통쨰로 교체된다")
    void analyze_통째로교체(){
        //given
        RecordResponse saved=recordService.create(userId,withAnalysis());
        RecordAnalysisRequest request=new RecordAnalysisRequest(
                "새로운 생각", null, null, null, 3
        );
        //when
        recordService.analyze(userId,saved.id(),request);
        em.flush();
        em.clear();
        //then
        ThoughtRecord found = recordRepository.findById(saved.id()).orElseThrow();
        assertThat(found.getNegativeThought()).isEqualTo("새로운 생각");
        assertThat(found.getDistortions()).isEmpty();
        assertThat(found.getEvidence()).isNull();
        assertThat(found.getAlternativeThought()).isNull();
        assertThat(found.getMoodAfter()).isEqualTo(3);
    }

    @Test
    @DisplayName("다른 화원의 일기를 분석하면 RECORD_NOT_FOUND 예외가 난다")
    void analyze_남의일기(){
        //given
        RecordResponse other=recordService.create(otherUserId(),checkInOnly());
        RecordAnalysisRequest request=new RecordAnalysisRequest("생각", null, null, null, 3);
        //when&then
        assertThatThrownBy(()->recordService.analyze(userId,other.id(),request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RECORD_NOT_FOUND);
    }
    @Test
    @DisplayName("삭제하면 일기와 감정/활동/인지 왜곡 데이터가 모두 지워진다")
    void delete_내일기(){
        //given
        RecordResponse saved=recordService.create(userId,withAnalysis());
        em.flush();
        //when
        recordService.delete(userId,saved.id());
        em.flush();
        em.clear();

        //then
        assertThat(recordRepository.findById(saved.id())).isEmpty();
        assertThat(countRows("record_emotions",saved.id())).isZero();
        assertThat(countRows("record_activities",saved.id())).isZero();
        assertThat(countRows("record_distortions",saved.id())).isZero();
    }
    @Test
    @DisplayName("다른 회원의 일기를 삭제하면 RECORD_NOT_FOUND에러가 나고 일기는 남아있다.")
    void delete_남의일기(){
        //given
        RecordResponse other=recordService.create(otherUserId(),checkInOnly());
        //when&then
        assertThatThrownBy(()->recordService.delete(userId,other.id()))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RECORD_NOT_FOUND);
        assertThat(recordRepository.findById(other.id())).isPresent();
    }

    //다른 회원을 하나 만들어 id를 돌려준다
    private Long otherUserId(){
        return userRepository.save(
                User.builder().email("other@example.com").password("pw").nickname("다른사람").build()
        ).getId();
    }

    @Test
    @DisplayName("기간을 지정하면 그 기간(종료일 하루 전체 포함)의 일기만 나온다")
    void getList_기간필터(){
        //given
        LocalDate base= LocalDate.of(2026,12,10);
        recordService.create(userId, recordedAt(base.minusDays(1).atTime(23,59),"범위 전"));
        recordService.create(userId, recordedAt(base.atStartOfDay(),"시작일 0시"));
        recordService.create(userId,recordedAt(base.plusDays(2).atTime(23,59),"종료일 밤"));
        recordService.create(userId,recordedAt(base.plusDays(3).atStartOfDay(),"범위 후"));
        //when
        PageResponse<RecordSummaryResponse> result=recordService.getList(
                userId,new RecordSearchCondition(base,base.plusDays(2),null),0,20);

        //then
        assertThat(result.content())
                .extracting(RecordSummaryResponse::title)
                .containsExactly("종료일 밤","시작일 0시");
    }

    @Test
    @DisplayName("analyzed=false면 분석하지 않은 일기만 나온다")
    void getList_분석안됨필터(){
        //given
        recordService.create(userId, checkInOnly());//분석 안됨
        recordService.create(userId, withAnalysis());//분석됨
        //when
        PageResponse<RecordSummaryResponse> result=recordService.getList(
                userId,new RecordSearchCondition(null,null,false),0,20);
        //then
        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).analyzed()).isFalse();
    }

    @Test
    @DisplayName("analyzed=true 면 분석한 일기만 나온다")
    void getList_분석됨필터(){
        //given
        recordService.create(userId,checkInOnly());
        recordService.create(userId,withAnalysis());

        //when
        PageResponse<RecordSummaryResponse> result=recordService.getList(
                userId,new RecordSearchCondition(null,null,true),0,20
        );
        //then
        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).analyzed()).isTrue();
    }

    @Test
    @DisplayName("기간과 분석 여부를 함께 지정하면 둘 다 만족하는 일기만 나온다")
    void getList_조건조합(){
        //given 범위 안 분석 안됨 1개, 범위 안 분석됨 1개, 범위 밖 분석 안 됨 1개
        LocalDate base= LocalDate.of(2026,12,10);
        recordService.create(userId,recordedAt(base.atTime(9,0),"범위 안/ 분석 안 됨"));
        recordService.create(userId,analyzedAt(base.atTime(10,0)));
        recordService.create(userId,recordedAt(base.minusDays(5).atTime(9,0),"범위 밖/ 분석 안 됨"));
        //when
        PageResponse<RecordSummaryResponse> result=recordService.getList(
                userId,new RecordSearchCondition(base,base,false),0,20
        );
        //then
        assertThat(result.content())
                .extracting(RecordSummaryResponse::title)
                .containsExactly("범위 안/ 분석 안 됨");
    }

    @Test
    @DisplayName("시작 날짜가 종료 날짜보다 늦으면 INVAL_ID_INPUT 예외가 난다")
    void getList_잘못된기간(){
        RecordSearchCondition condition=new RecordSearchCondition(
                LocalDate.of(2026,12,31),LocalDate.of(2026,12,1),null
        );
        assertThatThrownBy(()->recordService.getList(userId,condition,0,20))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_INPUT);
    }

    private RecordSearchCondition noCondition() {
        return new RecordSearchCondition(null, null, null);
    }

    //@ElementCollection 테이블에 해당 일기의 행이 몇 개 남았는지 직접 센다
    private long countRows(String table, Long userId) {
        Number count=(Number) em.createNativeQuery("SELECT COUNT(*) FROM " + table + " WHERE record_id = :id")
                .setParameter("id", userId)
                .getSingleResult();
        return count.longValue();
    }

    //특정 시각에 분석까지 한 일기
    private RecordCreateRequest analyzedAt(LocalDateTime recordedAt){
        return new RecordCreateRequest(
                recordedAt,2,Set.of(Emotion.ANXIOUS),null,
                "범위 안/ 분석됨",null,
                "생각",null,null,null,4
        );

    }

    @Test
    @DisplayName("통계는 지정한 기간의 내 기록만 대상으로 한다")
    void getStats_대상기록(){
        //given
        LocalDate base= LocalDate.of(2026,12,10);
        recordService.create(userId,recordedAt(base.atTime(9,0),"범위 안"));
        recordService.create(userId,recordedAt(base.minusDays(1).atTime(9,0),"범위 밖"));
        recordService.create(otherUserId(),recordedAt(base.atTime(9,0),"남의 일기"));
        //when
        RecordStatsResponse stats=recordService.getStats(userId,base,base);
        //then
        assertThat(stats.totalCount()).isEqualTo(1);
    }
    @Test
    @DisplayName("기간이 365일이 넘으면 INVALD_INPUT 예외가 난다")
    void getStats_기간초과(){
        LocalDate to= LocalDate.of(2026,12,10);

        assertThatThrownBy(()->recordService.getStats(userId,to.minusDays(365),to))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_INPUT);
    }



}