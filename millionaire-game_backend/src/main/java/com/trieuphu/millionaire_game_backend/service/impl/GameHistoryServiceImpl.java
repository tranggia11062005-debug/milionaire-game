package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.response.*;
import com.trieuphu.millionaire_game_backend.entity.GameSession;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.mapper.ApiMapper;
import com.trieuphu.millionaire_game_backend.repository.GameSessionRepository;
import com.trieuphu.millionaire_game_backend.repository.PlayerAnswerRepository;
import com.trieuphu.millionaire_game_backend.service.*;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@Transactional(readOnly = true)
public class GameHistoryServiceImpl implements GameHistoryService {
    private final GameSessionRepository sessions;
    private final PlayerAnswerRepository answers;
    private final CurrentUser actor;
    private final ObjectMapper json;

    public GameHistoryServiceImpl(GameSessionRepository sessions, PlayerAnswerRepository answers,
                                  CurrentUser actor, ObjectMapper json) {
        this.sessions = sessions;
        this.answers = answers;
        this.actor = actor;
        this.json = json;
    }

    @Override
    public PageResponse<SessionResponse> list(int page, int size) {
        Pagination.validate(page, size);
        var result = sessions.findByUserUserIdOrderByStartTimeDescSessionIdDesc(actor.id(), PageRequest.of(page, size))
                .map(ApiMapper::session);
        return PageResponse.from(result);
    }

    @Override
    public GameHistoryResponse detail(Long sessionId) {
        var session = visibleSession(sessionId);
        return new GameHistoryResponse(ApiMapper.session(session), submittedAnswers(sessionId));
    }

    @Override
    public List<PlayerAnswerResponse> answers(Long sessionId) {
        visibleSession(sessionId);
        return submittedAnswers(sessionId);
    }

    @Override
    public PlayerAnswerResponse answer(Long answerId) {
        var row = answers.answerDetail(answerId).orElseThrow(ApiException::missing);
        actor.requireOwnership(row.getOwnerId(), true);
        return view(row);
    }

    private GameSession visibleSession(Long id) {
        var session = sessions.findById(id).orElseThrow(ApiException::missing);
        actor.requireOwnership(session.user.userId, true);
        return session;
    }

    private List<PlayerAnswerResponse> submittedAnswers(Long sessionId) {
        return answers.history(sessionId).stream().map(this::view).toList();
    }

    private PlayerAnswerResponse view(PlayerAnswerRepository.HistoryRow row) {
        String chosen = null;
        AnswerResponse correct = null;
        if (row.getChoices() != null) {
            for (var option : json.readValue(row.getChoices(), AnswerResponse[].class)) {
                if (row.getAnswerId().equals(option.answerId())) chosen = option.answerText();
                if (option.isCorrect()) correct = option;
            }
        }
        return new PlayerAnswerResponse(row.getId(), row.getSessionId(), row.getLevel(), row.getQuestionId(),
                row.getContent(), row.getAnswerId(), chosen, correct, row.getCorrect(), row.getAnswerTime());
    }
}
