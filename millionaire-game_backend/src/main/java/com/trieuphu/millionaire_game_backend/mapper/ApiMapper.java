package com.trieuphu.millionaire_game_backend.mapper;

import com.trieuphu.millionaire_game_backend.dto.request.AnswerRequest;
import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;
import com.trieuphu.millionaire_game_backend.dto.response.RoleResponse;
import com.trieuphu.millionaire_game_backend.dto.response.SessionResponse;
import com.trieuphu.millionaire_game_backend.dto.response.UserResponse;
import com.trieuphu.millionaire_game_backend.entity.Answer;
import com.trieuphu.millionaire_game_backend.entity.GameSession;
import com.trieuphu.millionaire_game_backend.entity.Question;
import com.trieuphu.millionaire_game_backend.entity.Role;
import com.trieuphu.millionaire_game_backend.entity.User;

/** Explicit mappings keep persistence entities and private fields out of HTTP responses. */
public final class ApiMapper {
    private ApiMapper() {}

    public static UserResponse user(User u) {
        return new UserResponse(
                u.userId, u.username, u.fullName, u.email, u.phone, u.role.roleName, u.status, u.createdAt);
    }

    public static RoleResponse role(Role role) {
        return new RoleResponse(role.roleId, role.roleName);
    }

    public static AnswerResponse answer(Answer answer) {
        return new AnswerResponse(answer.answerId, answer.answerText, answer.isCorrect);
    }

    public static Answer newAnswer(Question question, AnswerRequest request) {
        Answer answer = new Answer();
        answer.question = question;
        updateAnswer(answer, request);
        return answer;
    }

    public static void updateAnswer(Answer answer, AnswerRequest request) {
        answer.answerText = request.answerText().strip();
        answer.isCorrect = request.isCorrect();
    }

    public static SessionResponse session(GameSession s) {
        return new SessionResponse(
                s.sessionId,
                s.user.userId,
                s.user.fullName,
                s.user.username,
                s.startTime,
                s.endTime,
                s.currentLevel,
                s.correctCount,
                s.totalMoney,
                s.safeMoney,
                s.status,
                s.endReason,
                s.answered,
                s.questionStartedAt,
                s.questionSeconds);
    }

}
