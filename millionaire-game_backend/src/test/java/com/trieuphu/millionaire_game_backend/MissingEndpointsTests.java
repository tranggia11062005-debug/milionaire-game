package com.trieuphu.millionaire_game_backend;

import com.trieuphu.millionaire_game_backend.entity.Answer;
import com.trieuphu.millionaire_game_backend.entity.GameSession;
import com.trieuphu.millionaire_game_backend.entity.PlayerAnswer;
import com.trieuphu.millionaire_game_backend.entity.Question;
import com.trieuphu.millionaire_game_backend.entity.Role;
import com.trieuphu.millionaire_game_backend.entity.User;
import com.trieuphu.millionaire_game_backend.repository.AnswerRepository;
import com.trieuphu.millionaire_game_backend.repository.DifficultyRepository;
import com.trieuphu.millionaire_game_backend.repository.GameSessionRepository;
import com.trieuphu.millionaire_game_backend.repository.PlayerAnswerRepository;
import com.trieuphu.millionaire_game_backend.repository.QuestionRepository;
import com.trieuphu.millionaire_game_backend.repository.RoleRepository;
import com.trieuphu.millionaire_game_backend.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("api-test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MissingEndpointsTests {
    private static final String PASSWORD = "api-test-password";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired RoleRepository roles;
    @Autowired UserRepository users;
    @Autowired GameSessionRepository sessions;
    @Autowired DifficultyRepository difficulties;
    @Autowired QuestionRepository questions;
    @Autowired AnswerRepository answers;
    @Autowired PlayerAnswerRepository playerAnswers;
    @Autowired PasswordEncoder passwords;

    private User admin;
    private User roleTarget;
    private GameSession recentWinner;
    private Instant from;
    private String adminToken;
    private String playerToken;
    private String roleTargetToken;

    @BeforeAll
    void seed() throws Exception {
        Role playerRole = roles.findByRoleNameIgnoreCase("PLAYER").orElseThrow();
        Role adminRole = roles.findByRoleNameIgnoreCase("ADMIN").orElseGet(() -> {
            Role role = new Role();
            role.roleName = "ADMIN";
            return roles.save(role);
        });
        String passwordHash = passwords.encode(PASSWORD);
        admin = user("api_admin", "API Admin", adminRole, passwordHash);
        User player = user("api_player", "API Player", playerRole, passwordHash);
        roleTarget = user("api_role_target", "API Role Target", playerRole, passwordHash);
        User formerWinner = user("api_old_rank", "Old Rank", playerRole, passwordHash);

        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        from = now.minus(5, ChronoUnit.DAYS);
        recentWinner = session(player, now.minus(1, ChronoUnit.DAYS), "WIN", 500, 15);
        GameSession recentLoss = session(player, now.minus(2, ChronoUnit.DAYS), "LOSE", 100, 2);
        session(formerWinner, now.minus(40, ChronoUnit.DAYS), "STOP", 600, 8);
        session(player, now.minus(1, ChronoUnit.HOURS), "IN_PROGRESS", 900, 12);

        Question question = new Question();
        question.content = "API integration test question";
        question.category = "Test";
        question.difficulty = difficulties.findAll().get(0);
        questions.save(question);
        recordAnswer(recentWinner, question, "Correct", true);
        recordAnswer(recentLoss, question, "Wrong", false);

        adminToken = login(admin.username);
        playerToken = login(player.username);
        roleTargetToken = login(roleTarget.username);
    }

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    @Transactional
    void adminCanDeleteAndRecreatePrizeWithTheNewValue() throws Exception {
        String path = "/api/prizes/1";
        mvc.perform(delete(path).header(HttpHeaders.AUTHORIZATION, playerToken))
                .andExpect(status().isForbidden());
        mvc.perform(delete(path).header(HttpHeaders.AUTHORIZATION, adminToken))
                .andExpect(status().isNoContent());
        mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, playerToken))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/prizes").header(HttpHeaders.AUTHORIZATION, adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("currentLevel", 1, "money", 210000))))
                .andExpect(status().isCreated());
        mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.money").value(210000));
    }

    @Test
    void passwordChangeAndResetRevokeSessions() throws Exception {
        Role playerRole = roles.findByRoleNameIgnoreCase("PLAYER").orElseThrow();
        User account = user("api_password", "API Password", playerRole, passwords.encode(PASSWORD));
        String initialToken = login(account.username);
        String changedPassword = "NewTestPassword!2";
        mvc.perform(put("/api/auth/change-password")
                        .header(HttpHeaders.AUTHORIZATION, initialToken).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("currentPassword", PASSWORD,
                                "newPassword", changedPassword, "confirmPassword", changedPassword))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.data").hasJsonPath());
        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, initialToken))
                .andExpect(status().isUnauthorized());

        String changedToken = login(account.username, changedPassword);
        User passwordResetAccount = users.findById(account.userId).orElseThrow();
        String resetToken = "A".repeat(43);
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(resetToken.getBytes(StandardCharsets.US_ASCII));
        passwordResetAccount.passwordResetTokenHash = HexFormat.of().formatHex(hash);
        passwordResetAccount.passwordResetExpiresAt = Instant.now().plus(1, ChronoUnit.MINUTES);
        users.save(passwordResetAccount);
        String resetPassword = "ResetTestPassword!3";
        var resetRequest = post("/api/auth/reset-password").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("token", resetToken, "password", resetPassword)));
        mvc.perform(resetRequest).andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        mvc.perform(resetRequest).andExpect(status().isBadRequest());
        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, changedToken))
                .andExpect(status().isUnauthorized());
        login(account.username, resetPassword);
    }

    @Test
    void rankingsRequireLoginAndUseOneFinishedBestGamePerPlayerInThePeriod() throws Exception {
        mvc.perform(get("/api/rankings")).andExpect(status().isUnauthorized());

        mvc.perform(get("/api/rankings").header(HttpHeaders.AUTHORIZATION, playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").doesNotExist())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].username").value("api_old_rank"))
                .andExpect(jsonPath("$.data[1].rank").value(2))
                .andExpect(jsonPath("$.data[1].username").value("api_player"))
                .andExpect(jsonPath("$.data[1].money").value(500));

        mvc.perform(get("/api/rankings").param("period", "week")
                        .header(HttpHeaders.AUTHORIZATION, playerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].username").value("api_player"));
    }

    @Test
    void rolesRequireAdminAndRoleChangesApplyToAnExistingSession() throws Exception {
        mvc.perform(get("/api/roles").header(HttpHeaders.AUTHORIZATION, playerToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/roles").header(HttpHeaders.AUTHORIZATION, adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.data[?(@.roleName == 'ADMIN')]").isNotEmpty())
                .andExpect(jsonPath("$.data[?(@.roleName == 'PLAYER')]").isNotEmpty());

        mvc.perform(patch("/api/users/{id}/role", roleTarget.userId)
                        .header(HttpHeaders.AUTHORIZATION, playerToken).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/users/{id}/role", admin.userId)
                        .header(HttpHeaders.AUTHORIZATION, adminToken).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"PLAYER\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/users/{id}/role", roleTarget.userId)
                        .header(HttpHeaders.AUTHORIZATION, adminToken).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.data.role").value("ADMIN"));
        mvc.perform(get("/api/roles").header(HttpHeaders.AUTHORIZATION, roleTargetToken))
                .andExpect(status().isOk());
    }

    @Test
    void adminHistoryFiltersAndPagesSessions() throws Exception {
        mvc.perform(get("/api/admin/game-history").header(HttpHeaders.AUTHORIZATION, playerToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/game-history")
                        .param("search", "API Player").param("status", "WIN").param("size", "1")
                        .param("from", from.toString()).header(HttpHeaders.AUTHORIZATION, adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").doesNotExist())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].sessionId").value(recentWinner.sessionId.intValue()));
    }

    @Test
    void adminStatisticsAggregateSessionsAndAnswersInTheDateWindow() throws Exception {
        mvc.perform(get("/api/admin/statistics").header(HttpHeaders.AUTHORIZATION, playerToken))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/statistics").param("from", from.toString())
                        .header(HttpHeaders.AUTHORIZATION, adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").doesNotExist())
                .andExpect(jsonPath("$.data.totalSessions").value(3))
                .andExpect(jsonPath("$.data.totalAnswers").value(2))
                .andExpect(jsonPath("$.data.correctAnswers").value(1))
                .andExpect(jsonPath("$.data.correctRate").value(50))
                .andExpect(jsonPath("$.data.statuses.WIN").value(1));
    }

    private String login(String username) throws Exception {
        return login(username, PASSWORD);
    }

    private String login(String username, String password) throws Exception {
        var login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("login", username, "password", password))))
                .andExpect(status().isOk()).andReturn();
        return "Bearer " + json.readTree(login.getResponse().getContentAsString()).path("accessToken").asString();
    }

    private User user(String username, String fullName, Role role, String passwordHash) {
        User user = new User();
        user.username = username;
        user.fullName = fullName;
        user.email = username + "@example.test";
        user.role = role;
        user.passwordHash = passwordHash;
        return users.save(user);
    }

    private GameSession session(User user, Instant start, String status, long money, int correctCount) {
        GameSession session = new GameSession();
        session.user = user;
        session.startTime = start;
        session.endTime = "IN_PROGRESS".equals(status) ? null : start.plus(5, ChronoUnit.MINUTES);
        session.status = status;
        session.totalMoney = money;
        session.correctCount = correctCount;
        return sessions.save(session);
    }

    private void recordAnswer(GameSession session, Question question, String text, boolean correct) {
        Answer answer = new Answer();
        answer.question = question;
        answer.answerText = text;
        answer.isCorrect = correct;
        answers.save(answer);
        PlayerAnswer playerAnswer = new PlayerAnswer();
        playerAnswer.session = session;
        playerAnswer.question = question;
        playerAnswer.answer = answer;
        playerAnswer.isCorrect = correct;
        playerAnswers.save(playerAnswer);
    }
}
