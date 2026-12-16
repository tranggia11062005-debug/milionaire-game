package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.request.SubmitAnswerRequest;
import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;
import com.trieuphu.millionaire_game_backend.dto.response.PrizeResponse;
import com.trieuphu.millionaire_game_backend.entity.Answer;
import com.trieuphu.millionaire_game_backend.entity.GameSession;
import com.trieuphu.millionaire_game_backend.entity.PlayerAnswer;
import com.trieuphu.millionaire_game_backend.entity.Question;
import com.trieuphu.millionaire_game_backend.entity.Role;
import com.trieuphu.millionaire_game_backend.entity.SessionQuestion;
import com.trieuphu.millionaire_game_backend.entity.User;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.repository.AnswerRepository;
import com.trieuphu.millionaire_game_backend.repository.GameSessionRepository;
import com.trieuphu.millionaire_game_backend.repository.QuestionRepository;
import com.trieuphu.millionaire_game_backend.repository.SessionQuestionRepository;
import com.trieuphu.millionaire_game_backend.repository.UserRepository;
import com.trieuphu.millionaire_game_backend.service.CurrentUser;
import com.trieuphu.millionaire_game_backend.service.PrizeService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameSessionServiceTest {
    @Mock GameSessionRepository sessions;
    @Mock SessionQuestionRepository sessionQuestions;
    @Mock UserRepository users;
    @Mock QuestionRepository questions;
    @Mock AnswerRepository answers;
    @Mock CurrentUser actor;
    @Mock EntityManager db;
    @Mock TypedQuery<SessionQuestion> snapshotQuery;
    @Mock PrizeService prizes;

    private final ObjectMapper json = new ObjectMapper();
    private final GameSession session = new GameSession();
    private GameSessionServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new GameSessionServiceImpl(sessions, sessionQuestions, users, questions, answers, actor, db, json, prizes);
        session.sessionId = 42L;
        session.user = new User();
        session.user.userId = 7L;
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 10})
    void correctAnswerAtMilestoneSavesHistoryAndIncreasesSafeMoney(int level) {
        loadSession();
        session.currentLevel = level;
        stubSnapshot(level, 17L);
        var answer = new Answer();
        when(db.getReference(Answer.class, 63L)).thenReturn(answer);

        var result = service.submit(42L, new SubmitAnswerRequest(17L, 63L));

        assertThat(result.session().answered()).isTrue();
        assertThat(session.currentLevel).isEqualTo(level);
        assertThat(session.correctCount).isEqualTo(1);
        assertThat(session.totalMoney).isEqualTo(level * 1000L);
        assertThat(session.safeMoney).isEqualTo(session.totalMoney);
        var saved = ArgumentCaptor.forClass(PlayerAnswer.class);
        verify(db).persist(saved.capture());
        assertThat(saved.getValue().answer).isSameAs(answer);
        assertThat(saved.getValue().level).isEqualTo(level);
        assertThat(saved.getValue().questionSnapshot).isEqualTo("Snapshot");
        assertThat(saved.getValue().chosenAnswerSnapshot).isEqualTo("Correct");
        assertThat(saved.getValue().isCorrect).isTrue();
    }

    @Test
    void wrongAnswerEndsGameAtSafeMoney() {
        loadSession();
        session.currentLevel = 8;
        session.totalMoney = 7000;
        session.safeMoney = 5000;
        stubSnapshot(8, 17L);

        service.submit(42L, new SubmitAnswerRequest(17L, 64L));

        assertThat(session.status).isEqualTo("LOSE");
        assertThat(session.endReason).isEqualTo("WRONG_ANSWER");
        assertThat(session.totalMoney).isEqualTo(5000);
        assertThat(session.correctCount).isZero();
        assertThat(session.endTime).isNotNull();
    }

    @Test
    void correctAnswerAtFinalLevelEndsGameAsWin() {
        loadSession();
        session.currentLevel = 15;
        stubSnapshot(15, 17L);

        service.submit(42L, new SubmitAnswerRequest(17L, 63L));

        assertThat(session.status).isEqualTo("WIN");
        assertThat(session.endReason).isEqualTo("COMPLETED");
        assertThat(session.totalMoney).isEqualTo(15_000);
    }

    @Test
    void nextQuestionResetsTimerAndAnsweredFlag() {
        loadSession();
        session.answered = true;
        session.questionStartedAt = Instant.EPOCH;
        stubSnapshot(2, 18L);

        var question = service.next(42L);

        assertThat(question.questionId()).isEqualTo(18L);
        assertThat(session.currentLevel).isEqualTo(2);
        assertThat(session.answered).isFalse();
        assertThat(session.questionStartedAt).isAfter(Instant.EPOCH);
    }

    @Test
    void rejectsSkippingUnansweredQuestion() {
        loadSession();
        assertThatThrownBy(() -> service.next(42L))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.status).isEqualTo(HttpStatus.CONFLICT));
        assertThat(session.currentLevel).isEqualTo(1);
        verifyNoInteractions(db);
    }

    @Test
    void rejectsSubmittingTheSameQuestionTwice() {
        loadSession();
        session.answered = true;
        assertThatThrownBy(() -> service.submit(42L, new SubmitAnswerRequest(17L, 63L)))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.status).isEqualTo(HttpStatus.CONFLICT));
        verifyNoInteractions(db);
    }

    @Test
    void rejectsStartingWhenOneDifficultyHasFewerThanFiveQuestions() {
        stubNewPlayerAndPrizes();
        when(questions.findPlayableByDifficulty("Dễ"))
                .thenReturn(IntStream.rangeClosed(1, 4).mapToObj(i -> question(i)).toList());

        assertThatThrownBy(service::start)
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.status).isEqualTo(HttpStatus.CONFLICT));
        verifyNoInteractions(db, sessionQuestions);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void picksFiveQuestionsPerDifficultyEvenWhenOneRecentQuestionMustBeReused(boolean hasHistory) {
        stubNewPlayerAndPrizes();
        if (hasHistory) {
            var previous = new GameSession();
            previous.sessionId = 41L;
            when(sessions.findTop5ByUserUserIdOrderByStartTimeDescSessionIdDesc(7L)).thenReturn(List.of(previous));
            var recent = mock(SessionQuestionRepository.QuestionUsage.class);
            when(recent.getQuestionId()).thenReturn(1L);
            when(recent.getAppearances()).thenReturn(1L);
            when(recent.getRecentAppearances()).thenReturn(1L);
            when(sessionQuestions.summarizeUsage(7L, List.of(41L))).thenReturn(List.of(recent));
        }
        when(questions.findPlayableByDifficulty("Dễ")).thenReturn(candidates(1));
        when(questions.findPlayableByDifficulty("Trung bình")).thenReturn(candidates(11));
        when(questions.findPlayableByDifficulty("Khó")).thenReturn(candidates(21));
        when(answers.findByQuestionQuestionIdAndActiveTrueOrderByAnswerId(any()))
                .thenReturn(List.of(answer(63L, true), answer(64L, false)));

        service.start();

        var saved = ArgumentCaptor.forClass(SessionQuestion.class);
        verify(db, times(15)).persist(saved.capture());
        var snapshots = saved.getAllValues();
        assertThat(snapshots).extracting(item -> item.level)
                .containsExactlyElementsOf(IntStream.rangeClosed(1, 15).boxed().toList());
        assertThat(snapshots.subList(0, 5)).extracting(item -> item.question.questionId)
                .containsExactlyInAnyOrder(1L, 2L, 3L, 4L, 5L);
        assertThat(snapshots.subList(5, 10)).extracting(item -> item.question.questionId)
                .containsExactlyInAnyOrder(11L, 12L, 13L, 14L, 15L);
        assertThat(snapshots.subList(10, 15)).extracting(item -> item.question.questionId)
                .containsExactlyInAnyOrder(21L, 22L, 23L, 24L, 25L);
        if (hasHistory) {
            assertThat(snapshots.get(4).question.questionId).isEqualTo(1L);
        } else {
            verifyNoInteractions(sessionQuestions);
        }
    }

    private void loadSession() {
        session.questionSeconds = 3600;
        when(sessions.lock(42L)).thenReturn(Optional.of(session));
    }

    private void stubSnapshot(int level, long questionId) {
        var snapshot = new SessionQuestion();
        snapshot.question = question(questionId);
        snapshot.level = level;
        snapshot.contentSnapshot = "Snapshot";
        snapshot.prizeMoney = level * 1000L;
        snapshot.answersSnapshot = json.writeValueAsString(List.of(
                new AnswerResponse(63L, "Correct", true), new AnswerResponse(64L, "Wrong", false)));
        when(db.createQuery(anyString(), eq(SessionQuestion.class))).thenReturn(snapshotQuery);
        when(snapshotQuery.setParameter("session", session)).thenReturn(snapshotQuery);
        when(snapshotQuery.setParameter("level", level)).thenReturn(snapshotQuery);
        when(snapshotQuery.getSingleResult()).thenReturn(snapshot);
    }

    private void stubNewPlayerAndPrizes() {
        session.user.status = true;
        session.user.role = new Role();
        session.user.role.roleName = "PLAYER";
        when(actor.id()).thenReturn(7L);
        when(users.lockById(7L)).thenReturn(Optional.of(session.user));
        when(prizes.list()).thenReturn(IntStream.rangeClosed(1, 15)
                .mapToObj(level -> new PrizeResponse(level, level * 1000L)).toList());
    }

    private List<Question> candidates(int firstId) {
        return IntStream.range(firstId, firstId + 5).mapToObj(this::question).toList();
    }

    private Question question(long id) {
        var question = new Question();
        question.questionId = id;
        question.content = "Question " + id;
        return question;
    }

    private Answer answer(long id, boolean correct) {
        var answer = new Answer();
        answer.answerId = id;
        answer.answerText = "Answer " + id;
        answer.isCorrect = correct;
        return answer;
    }
}
