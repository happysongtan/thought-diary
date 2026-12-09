package com.soonja.thought_diary.user.repository;

import com.soonja.thought_diary.TestcontainersConfiguration;
import com.soonja.thought_diary.global.config.JpaConfig;
import com.soonja.thought_diary.user.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({TestcontainersConfiguration.class, JpaConfig.class})
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("이메일로 유저를 조회할 수 있다")
    void findByEmail() {
        //given
        userRepository.save(createUser("test@example.com"));

        //when
        Optional<User> found = userRepository.findByEmail("test@example.com");

        //then
        assertThat(found).isPresent();
        assertThat(found.get().getNickname()).isEqualTo("닉네임");
        assertThat(found.get().getCreatedAt()).isNotNull();   // Auditing 동작 확인
    }

    @Test
    @DisplayName("없는 이메일로 조회하면 빈 Optional을 반환한다")
    void findByEmail_notFound() {
        //given
        userRepository.save(createUser("test@example.com"));

        //when
        Optional<User> found = userRepository.findByEmail("none@example.com");

        //then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("이메일이 존재하면 true, 없으면 false를 반환한다")
    void existsByEmail() {
        //given
        userRepository.save(createUser("test@example.com"));

        //when
        boolean exists = userRepository.existsByEmail("test@example.com");
        boolean notExists = userRepository.existsByEmail("none@example.com");

        //then
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    @DisplayName("같은 이메일로 저장하면 예외가 발생한다")
    void duplicateEmail() {
        //given
        userRepository.saveAndFlush(createUser("test@example.com"));

        //when & then
        assertThatThrownBy(() -> userRepository.saveAndFlush(createUser("test@example.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private User createUser(String email) {
        return User.builder()
                .email(email)
                .password("password")
                .nickname("닉네임")
                .build();
    }
}
