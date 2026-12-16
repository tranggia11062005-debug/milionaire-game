package com.trieuphu.millionaire_game_backend;

import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;
import com.trieuphu.millionaire_game_backend.entity.Answer;
import com.trieuphu.millionaire_game_backend.entity.GameSession;
import com.trieuphu.millionaire_game_backend.entity.Question;
import com.trieuphu.millionaire_game_backend.entity.Role;
import com.trieuphu.millionaire_game_backend.entity.SessionQuestion;
import com.trieuphu.millionaire_game_backend.entity.User;
import com.trieuphu.millionaire_game_backend.repository.AnswerRepository;
import com.trieuphu.millionaire_game_backend.repository.DifficultyRepository;
import com.trieuphu.millionaire_game_backend.repository.GameSessionRepository;
import com.trieuphu.millionaire_game_backend.repository.QuestionRepository;
import com.trieuphu.millionaire_game_backend.repository.RoleRepository;
import com.trieuphu.millionaire_game_backend.repository.SessionQuestionRepository;
import com.trieuphu.millionaire_game_backend.repository.UserRepository;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties =
        "spring.datasource.url=jdbc:h2:mem:game-session-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@ActiveProfiles("api-test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GameSessionAccessTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired RoleRepository roles;
    @Autowired UserRepository users;
    @Autowired GameSessionRepository sessions;
    @Autowired SessionQuestionRepository snapshots;
    @Autowired DifficultyRepository difficulties;
    @Autowired QuestionRepository questions;
    @Autowired AnswerRepository answers;
    @Autowired EntityManager db;

    private User player;
    private User otherPlayer;
    private User admin;

    @BeforeAll
    void createUsers() {
        Role playerRole = roles.findByRoleNameIgnoreCase("PLAYER").orElseThrow();
        Role adminRole = roles.findByRoleNameIgnoreCase("ADMIN").orElseGet(() -> {
            Role role = new Role();
            role.roleName = "ADMIN";
            return roles.save(role);
        });
        player = createUser("flow_player", playerRole);
        otherPlayer = createUser("flow_other", playerRole);
        admin = createUser("flow_admin", adminRole);
    }

    @Test
    void lifelineUsesThePlayersCurrentSnapshot() throws Exception {
        GameSession session = createSession(Instant.now().plusSeconds(60));
        Question question = new Question();
        question.content = "Question fixture";
        question.category = "Integration test";
        question.difficulty = difficulties.findAll().get(0);
        questions.save(question);

        SessionQuestion snapshot = new SessionQuestion();
        snapshot.session = session;
        snapshot.question = question;
        snapshot.level = session.currentLevel;
        snapshot.contentSnapshot = question.content;
        snapshot.answersSnapshot = json.writeValueAsString(List.of(
                createChoice(question, "Correct", true),
                createChoice(question, "Wrong one", false),
                createChoice(question, "Wrong two", false)));
        snapshots.save(snapshot);

        String sessionPath = "/api/game-sessions/" + session.sessionId;
        mvc.perform(get(sessionPath).with(as(admin))).andExpect(status().isOk());
        mvc.perform(get(sessionPath + "/current-question").with(as(admin))).andExpect(status().isForbidden());
        mvc.perform(get(sessionPath + "/lifelines").with(as(otherPlayer))).andExpect(status().isForbidden());
        mvc.perform(post(sessionPath + "/lifelines/fifty-fifty").with(as(otherPlayer)))
                .andExpect(status().isForbidden());
        mvc.perform(get(sessionPath + "/current-question").with(as(player)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.answers.length()").value(3))
                .andExpect(jsonPath("$.data.answers[0].isCorrect").doesNotExist());

        var result = mvc.perform(post(sessionPath + "/lifelines/fifty-fifty").with(as(player)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.result.eliminatedAnswerIds.length()").value(1))
                .andReturn();
        long removed = json.readTree(result.getResponse().getContentAsString())
                .at("/data/result/eliminatedAnswerIds/0").asLong();
        mvc.perform(get(sessionPath + "/current-question").with(as(player)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.answers.length()").value(2));
        mvc.perform(post(sessionPath + "/submit-answer").with(as(player)).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("questionId", question.questionId, "answerId", removed))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void expiredLifelineAttemptPersistsTheTimeout() throws Exception {
        GameSession session = createSession(Instant.now().minusSeconds(120));
        mvc.perform(post("/api/game-sessions/{id}/lifelines/audience", session.sessionId).with(as(player)))
                .andExpect(status().isConflict());

        GameSession expired = sessions.findById(session.sessionId).orElseThrow();
        assertThat(expired.status).isEqualTo("LOSE");
        assertThat(expired.endReason).isEqualTo("TIMEOUT");
    }

    @Test
    @Transactional
    void startPrefersQuestionsOutsideTheLastFiveSessionsThenLeastUsed() throws Exception {
        questions.findAll().forEach(question -> question.active = false);
        User returningPlayer = createUser("returning_player", player.role);
        Question freshA = playableQuestion("Fresh A", "Dễ");
        Question freshB = playableQuestion("Fresh B", "Dễ");
        Question freshC = playableQuestion("Fresh C", "Dễ");
        Question usedOnce = playableQuestion("Used once", "Dễ");
        Question usedTwice = playableQuestion("Used twice", "Dễ");
        Question usedThreeTimes = playableQuestion("Used three times", "Dễ");
        Question recent = playableQuestion("Recent", "Dễ");
        Question invalid = playableQuestion("Two correct options", "Dễ");
        createChoice(invalid, "Another correct option", true);
        for (int index = 1; index <= 5; index++) {
            Question medium = playableQuestion("Medium " + index, "Trung bình");
            playableQuestion("Hard " + index, "Khó");
            recordQuestionHistory(returningPlayer, index, index == 5 ? recent : medium);
        }
        recordQuestionHistory(returningPlayer, 6, usedOnce, usedTwice, usedThreeTimes);
        recordQuestionHistory(returningPlayer, 7, usedTwice, usedThreeTimes);
        recordQuestionHistory(returningPlayer, 8, usedThreeTimes);
        recordQuestionHistory(otherPlayer, 1, freshA, freshB, freshC);

        var result = mvc.perform(post("/api/game-sessions").with(as(returningPlayer)))
                .andExpect(status().isCreated()).andReturn();
        long sessionId = json.readTree(result.getResponse().getContentAsString()).at("/data/sessionId").asLong();
        List<Long> selected = db.createQuery("""
                select sq.question.questionId from SessionQuestion sq
                where sq.session.sessionId = :sessionId order by sq.level
                """, Long.class).setParameter("sessionId", sessionId).getResultList();

        assertThat(selected).hasSize(15).doesNotHaveDuplicates();
        assertThat(selected.subList(0, 3))
                .containsExactlyInAnyOrder(freshA.questionId, freshB.questionId, freshC.questionId);
        assertThat(selected.subList(3, 5)).containsExactly(usedOnce.questionId, usedTwice.questionId);

        freshC.active = false;
        usedThreeTimes.active = false;
        mvc.perform(post("/api/game-sessions/{id}/stop", sessionId).with(as(returningPlayer)))
                .andExpect(status().isOk());
        var fallback = mvc.perform(post("/api/game-sessions").with(as(returningPlayer)))
                .andExpect(status().isCreated()).andReturn();
        long fallbackId = json.readTree(fallback.getResponse().getContentAsString()).at("/data/sessionId").asLong();
        assertThat(db.createQuery("""
                select sq.question.questionId from SessionQuestion sq
                where sq.session.sessionId = :sessionId and sq.level <= 5
                """, Long.class).setParameter("sessionId", fallbackId).getResultList())
                .containsExactlyInAnyOrder(freshA.questionId, freshB.questionId, usedOnce.questionId,
                        usedTwice.questionId, recent.questionId);
    }

    private Question playableQuestion(String content, String difficulty) {
        Question question = new Question();
        question.content = content;
        question.category = "Selection test";
        question.difficulty = difficulties.findAll().stream()
                .filter(candidate -> difficulty.equals(candidate.levelName)).findFirst().orElseThrow();
        questions.save(question);
        createChoice(question, "Correct answer", true);
        createChoice(question, "Wrong answer", false);
        return question;
    }

    private void recordQuestionHistory(User user, int daysAgo, Question... previousQuestions) {
        GameSession session = new GameSession();
        session.user = user;
        session.startTime = Instant.now().minus(daysAgo, ChronoUnit.DAYS);
        session.endTime = session.startTime.plusSeconds(60);
        session.status = "STOP";
        sessions.save(session);
        int level = 1;
        for (Question question : previousQuestions) {
            SessionQuestion snapshot = new SessionQuestion();
            snapshot.session = session;
            snapshot.question = question;
            snapshot.level = level++;
            snapshot.contentSnapshot = question.content;
            snapshot.answersSnapshot = "[]";
            snapshots.save(snapshot);
        }
    }

    private User createUser(String username, Role role) {
        User user = new User();
        user.username = username;
        user.fullName = username;
        user.email = username + "@example.test";
        user.passwordHash = "unused-test-password-hash";
        user.role = role;
        return users.save(user);
    }

    private GameSession createSession(Instant questionStartedAt) {
        GameSession session = new GameSession();
        session.user = player;
        session.questionStartedAt = questionStartedAt;
        return sessions.save(session);
    }

    private AnswerResponse createChoice(Question question, String text, boolean correct) {
        Answer answer = new Answer();
        answer.question = question;
        answer.answerText = text;
        answer.isCorrect = correct;
        answers.save(answer);
        return new AnswerResponse(answer.answerId, text, correct);
    }

    private static RequestPostProcessor as(User user) {
        return jwt().jwt(token -> token.subject(user.userId.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_" + user.role.roleName));
    }
}
