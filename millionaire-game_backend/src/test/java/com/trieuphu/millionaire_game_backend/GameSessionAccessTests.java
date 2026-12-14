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
import java.time.Instant;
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
