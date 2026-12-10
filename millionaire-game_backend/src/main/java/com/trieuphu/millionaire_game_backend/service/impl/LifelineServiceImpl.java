package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;
import com.trieuphu.millionaire_game_backend.dto.response.LifelineResponse;
import com.trieuphu.millionaire_game_backend.dto.response.LifelineResponse.Effect;
import com.trieuphu.millionaire_game_backend.entity.*;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.repository.*;
import com.trieuphu.millionaire_game_backend.service.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class LifelineServiceImpl implements LifelineService {
    private final GameSessionService games;
    private final GameSessionRepository sessions;
    private final SessionQuestionRepository questions;
    private final LifelineUsageRepository usages;
    private final CurrentUser actor;
    private final ObjectMapper json;

    public LifelineServiceImpl(GameSessionService games, GameSessionRepository sessions,
                               SessionQuestionRepository questions, LifelineUsageRepository usages,
                               CurrentUser actor, ObjectMapper json) {
        this.games = games;
        this.sessions = sessions;
        this.questions = questions;
        this.usages = usages;
        this.actor = actor;
        this.json = json;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LifelineResponse> list(Long id) {
        GameSession session = sessions.findById(id).orElseThrow(ApiException::missing);
        if (!session.user.userId.equals(actor.id())) throw ApiException.forbidden();
        var history = new EnumMap<LifelineType, LifelineResponse>(LifelineType.class);
        for (var usage : usages.findBySessionSessionId(id)) {
            history.put(usage.type, view(usage, json.readValue(usage.resultJson, Effect.class)));
        }
        return Arrays.stream(LifelineType.values()).map(type -> history.getOrDefault(type,
                new LifelineResponse(type, false, null, null, null))).toList();
    }

    @Override
    @Transactional(noRollbackFor = GameSessionServiceImpl.TimeExpired.class)
    public LifelineResponse use(Long id, LifelineType type) {
        // current() locks the session and checks ownership, deadline and answer state.
        var current = games.current(id);
        if (usages.existsBySessionSessionIdAndType(id, type)) {
            throw ApiException.conflict("Quyền trợ giúp này đã được sử dụng trong phiên.");
        }
        var question = questions.findCurrent(id, actor.id(), current.level()).orElseThrow(ApiException::missing);
        var options = Arrays.asList(json.readValue(question.playableAnswers(), AnswerResponse[].class));
        var correct = options.stream().filter(AnswerResponse::isCorrect).findFirst()
                .orElseThrow(() -> ApiException.conflict("Câu hỏi thiếu đáp án đúng."));
        Effect effect = switch (type) {
            case FIFTY_FIFTY -> eliminate(question, options);
            case AUDIENCE -> poll(options, correct);
            case PHONE -> suggest(options, correct, false, question.explanationSnapshot);
            case EXPERT -> suggest(options, correct, true, question.explanationSnapshot);
        };
        var usage = new LifelineUsage();
        usage.session = question.session;
        usage.type = type;
        usage.level = current.level();
        usage.usedAt = Instant.now();
        usage.resultJson = json.writeValueAsString(effect);
        usages.save(usage);
        return view(usage, effect);
    }

    private Effect eliminate(SessionQuestion question, List<AnswerResponse> options) {
        if (options.size() <= 2) {
            throw ApiException.conflict("Câu hỏi đã chỉ còn hai lựa chọn.");
        }
        var wrong = new ArrayList<>(options.stream().filter(a -> !a.isCorrect()).map(AnswerResponse::answerId).toList());
        Collections.shuffle(wrong);
        var removed = List.copyOf(wrong.subList(0, options.size() - 2));
        var remaining = options.stream().filter(a -> !removed.contains(a.answerId())).toList();
        question.remainingAnswersSnapshot = json.writeValueAsString(remaining);
        return new Effect(removed, null, null, null);
    }

    private static Effect poll(List<AnswerResponse> options, AnswerResponse correct) {
        var votes = new LinkedHashMap<Long,Integer>();
        options.forEach(a -> votes.put(a.answerId(), 0));
        var random = ThreadLocalRandom.current();
        for (int i = 0; i < 100; i++) {
            var choice = random.nextBoolean() ? correct : options.get(random.nextInt(options.size()));
            votes.merge(choice.answerId(), 1, Integer::sum);
        }
        return new Effect(null, votes, null, null);
    }

    private static Effect suggest(List<AnswerResponse> options, AnswerResponse correct, boolean expert, String explanation) {
        var random = ThreadLocalRandom.current();
        var suggestion = expert || random.nextInt(4) != 0 ? correct : options.get(random.nextInt(options.size()));
        String hint = expert && explanation != null && !explanation.isBlank() ? explanation : suggestion.answerText();
        return new Effect(null, null, suggestion.answerId(), hint);
    }

    private static LifelineResponse view(LifelineUsage usage, Effect effect) {
        return new LifelineResponse(usage.type, true, usage.usedAt, usage.level, effect);
    }
}
