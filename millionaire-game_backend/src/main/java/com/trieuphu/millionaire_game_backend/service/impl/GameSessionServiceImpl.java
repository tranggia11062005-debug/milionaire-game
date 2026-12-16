package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.request.SubmitAnswerRequest;
import com.trieuphu.millionaire_game_backend.dto.response.*;
import com.trieuphu.millionaire_game_backend.entity.*;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.mapper.ApiMapper;
import com.trieuphu.millionaire_game_backend.repository.*;
import com.trieuphu.millionaire_game_backend.service.*;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@Transactional(noRollbackFor = GameSessionServiceImpl.TimeExpired.class)
public class GameSessionServiceImpl implements GameSessionService {
    private static final List<String> DIFFICULTIES = List.of("Dễ", "Trung bình", "Khó");
    private static final int QUESTIONS_PER_DIFFICULTY = 5;
    private final PrizeService prizes;
    private final GameSessionRepository sessions;
    private final SessionQuestionRepository sessionQuestions;
    private final UserRepository users;
    private final QuestionRepository questions;
    private final AnswerRepository answers;
    private final CurrentUser actor;
    private final EntityManager db;
    private final ObjectMapper json;

    public GameSessionServiceImpl(GameSessionRepository sessions, SessionQuestionRepository sessionQuestions,
                                 UserRepository users, QuestionRepository questions, AnswerRepository answers,
                                 CurrentUser actor, EntityManager db, ObjectMapper json, PrizeService prizes) {
        this.sessions = sessions;
        this.sessionQuestions = sessionQuestions;
        this.users = users;
        this.questions = questions;
        this.answers = answers;
        this.actor = actor;
        this.db = db;
        this.json = json;
        this.prizes = prizes;
    }

    @Override
    public SessionResponse start() {
        User player = users.lockById(actor.id()).filter(u -> u.status).orElseThrow(ApiException::invalidSession);
        if (!"PLAYER".equals(player.role.roleName)) throw ApiException.forbidden();
        sessions.findFirstByUserUserIdAndStatusOrderBySessionIdDesc(player.userId, "IN_PROGRESS").ifPresent(previous -> {
            if (!expire(previous)) throw ApiException.conflict("Bạn đang có một phiên chơi.");
        });
        var ladder = prizes.list();
        if (ladder.size() != 15) {
            throw ApiException.conflict("Cần cấu hình đủ 15 mốc tiền thưởng để bắt đầu phiên chơi.");
        }

        var recentSessionIds = sessions.findTop5ByUserUserIdOrderByStartTimeDescSessionIdDesc(player.userId)
                .stream().map(previous -> previous.sessionId).toList();
        Map<Long, Long> appearances = new HashMap<>();
        Set<Long> recentlyUsed = new HashSet<>();
        if (!recentSessionIds.isEmpty()) {
            for (var usage : sessionQuestions.summarizeUsage(player.userId, recentSessionIds)) {
                appearances.put(usage.getQuestionId(), usage.getAppearances());
                if (usage.getRecentAppearances() > 0) {
                    recentlyUsed.add(usage.getQuestionId());
                }
            }
        }
        Comparator<Question> priority = Comparator
                .comparing((Question q) -> recentlyUsed.contains(q.questionId))
                .thenComparingLong(q -> appearances.getOrDefault(q.questionId, 0L));

        GameSession session = new GameSession();
        session.user = player;
        sessions.save(session);
        int level = 1;
        for (String difficulty : DIFFICULTIES) {
            var candidates = new ArrayList<>(questions.findPlayableByDifficulty(difficulty));
            if (candidates.size() < QUESTIONS_PER_DIFFICULTY) {
                throw ApiException.conflict("Cần ít nhất 5 câu hỏi hợp lệ ở mức " + difficulty + ".");
            }
            // Stable sorting keeps the shuffled order among questions with equal priority.
            Collections.shuffle(candidates);
            candidates.sort(priority);
            for (Question q : candidates.subList(0, QUESTIONS_PER_DIFFICULTY)) {
                snapshot(session, level, q, ladder.get(level - 1).money());
                level++;
            }
        }
        session.questionStartedAt = Instant.now();
        return ApiMapper.session(session);
    }

    private void snapshot(GameSession session, int level, Question q, long prizeMoney) {
        var options = answers.findByQuestionQuestionIdAndActiveTrueOrderByAnswerId(q.questionId).stream()
                .map(ApiMapper::answer).toList();
        if (!AnswerRules.hasValidCount(options.size())
                || !AnswerRules.hasSingleCorrect(options.stream().filter(AnswerResponse::isCorrect).count())) {
            throw ApiException.conflict("Đáp án vừa thay đổi. Vui lòng bắt đầu lại phiên chơi.");
        }

        var item = new SessionQuestion();
        item.session = session;
        item.question = q;
        item.level = level;
        item.contentSnapshot = q.content;
        item.explanationSnapshot = q.explanation;
        item.answersSnapshot = json.writeValueAsString(options);
        item.prizeMoney = prizeMoney;
        db.persist(item);
    }

    @Override
    public SessionResponse get(Long id) {
        GameSession s = load(id, true);
        expire(s);
        return ApiMapper.session(s);
    }

    @Override
    public PlayerQuestionResponse current(Long id) {
        return playerView(currentQuestion(id));
    }

    @Override
    public CurrentQuestion currentQuestion(Long id) {
        return questionInPlay(requireUnanswered(id));
    }

    @Override
    public AnswerResult submit(Long id, SubmitAnswerRequest request) {
        GameSession s = requireUnanswered(id);
        SessionQuestion q = item(s);
        if (!request.questionId().equals(q.question.questionId)) throw ApiException.conflict("Câu hỏi không phải câu hiện tại.");
        var choices = options(q);
        var chosen = choices.stream().filter(a -> request.answerId().equals(a.answerId())).findFirst()
                .orElseThrow(() -> ApiException.bad("Đáp án không thuộc câu hỏi hiện tại."));
        var correct = choices.stream().filter(AnswerResponse::isCorrect).findFirst().orElseThrow();
        PlayerAnswer record = new PlayerAnswer();

        record.session = s;
        record.question = q.question;
        record.answer = db.getReference(Answer.class, chosen.answerId());

// Bổ sung dữ liệu lịch sử trả lời
        record.level = q.level;
        record.questionSnapshot = q.contentSnapshot;
        record.chosenAnswerSnapshot = chosen.answerText();
        record.correctAnswerSnapshot = correct.answerText();

        record.isCorrect = chosen.isCorrect();
        record.answerTime = Instant.now();

        db.persist(record);
        s.answered = true;
        if (chosen.isCorrect()) {
            s.correctCount++;
            s.totalMoney = q.prizeMoney;
            if (q.level == 5 || q.level == 10) s.safeMoney = s.totalMoney;
            if (q.level == 15) finish(s, "WIN", "COMPLETED");
        } else {
            s.totalMoney = s.safeMoney;
            finish(s, "LOSE", "WRONG_ANSWER");
        }
        return new AnswerResult(chosen.isCorrect(), correct.answerId(), q.explanationSnapshot, ApiMapper.session(s));
    }

    @Override
    public PlayerQuestionResponse next(Long id) {
        var s = playing(id);
        if (!s.answered) throw ApiException.conflict("Cần trả lời câu hiện tại trước.");
        s.currentLevel++;
        s.answered = false;
        s.questionStartedAt = Instant.now();
        return playerView(questionInPlay(s));
    }

    @Override
    public SessionResponse stop(Long id) {
        var s = playing(id);
        finish(s, "STOP", "PLAYER_STOP");
        return ApiMapper.session(s);
    }

    @Override
    public SessionResponse result(Long id) {
        var result = get(id);
        if ("IN_PROGRESS".equals(result.status())) throw ApiException.conflict("Phiên chơi đang diễn ra.");
        return result;
    }

    private GameSession load(Long id, boolean allowAdmin) {
        var s = sessions.lock(id).orElseThrow(ApiException::missing);
        actor.requireOwnership(s.user.userId, allowAdmin);
        return s;
    }

    private GameSession requireUnanswered(Long id) {
        GameSession session = playing(id);
        if (session.answered) throw ApiException.conflict("Câu hỏi đã được trả lời.");
        return session;
    }

    private GameSession playing(Long id) {
        var s = load(id, false);
        if (expire(s)) throw new TimeExpired();
        if (!"IN_PROGRESS".equals(s.status)) throw ApiException.conflict("Phiên chơi đã kết thúc.");
        return s;
    }

    private boolean expire(GameSession s) {
        if ("IN_PROGRESS".equals(s.status) && !s.answered &&
                !Instant.now().isBefore(s.questionStartedAt.plusSeconds(s.questionSeconds))) {
            s.totalMoney = s.safeMoney;
            finish(s, "LOSE", "TIMEOUT");
            return true;
        }
        return false;
    }

    static class TimeExpired extends ApiException {
        TimeExpired() { super(HttpStatus.CONFLICT, "Đã hết thời gian trả lời."); }
    }

    private static void finish(GameSession s, String status, String reason) {
        s.status = status;
        s.endReason = reason;
        s.endTime = Instant.now();
    }

    private SessionQuestion item(GameSession s) {
        return db.createQuery("select q from SessionQuestion q where q.session=:session and q.level=:level", SessionQuestion.class)
                .setParameter("session", s).setParameter("level", s.currentLevel).getSingleResult();
    }

    private List<AnswerResponse> options(SessionQuestion q) {
        return Arrays.asList(json.readValue(q.playableAnswers(), AnswerResponse[].class));
    }

    private CurrentQuestion questionInPlay(GameSession session) {
        var snapshot = item(session);
        return new CurrentQuestion(snapshot, options(snapshot));
    }

    private PlayerQuestionResponse playerView(CurrentQuestion question) {
        var q = question.snapshot();
        var choices = question.options().stream()
                .map(a -> new PlayerQuestionResponse.Choice(a.answerId(), a.answerText())).toList();
        return new PlayerQuestionResponse(q.question.questionId, q.level, q.contentSnapshot, choices);
    }
}
