package com.trieuphu.millionaire_game_backend.mapper;

//import com.trieuphu.millionaire_game_backend.dto.request.AnswerRequest;
//import com.trieuphu.millionaire_game_backend.dto.request.ProfileRequest;
//import com.trieuphu.millionaire_game_backend.dto.request.QuestionRequest;
//import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;
//import com.trieuphu.millionaire_game_backend.dto.response.DifficultyResponse;
//import com.trieuphu.millionaire_game_backend.dto.response.PlayerAnswerResponse;
//import com.trieuphu.millionaire_game_backend.dto.response.PrizeResponse;
//import com.trieuphu.millionaire_game_backend.dto.response.QuestionResponse;
//import com.trieuphu.millionaire_game_backend.dto.response.RoleResponse;
import com.trieuphu.millionaire_game_backend.dto.response.SessionResponse;
import com.trieuphu.millionaire_game_backend.dto.response.UserResponse;
import com.trieuphu.millionaire_game_backend.entity.Answer;
import com.trieuphu.millionaire_game_backend.entity.Difficulty;
import com.trieuphu.millionaire_game_backend.entity.GameSession;
//import com.trieuphu.millionaire_game_backend.entity.PlayerAnswer;
import com.trieuphu.millionaire_game_backend.entity.Prize;
import com.trieuphu.millionaire_game_backend.entity.Question;
import com.trieuphu.millionaire_game_backend.entity.Role;
import com.trieuphu.millionaire_game_backend.entity.User;
import java.util.*;

/** Explicit mappings keep persistence entities and private fields out of HTTP responses. */
public final class ApiMapper {
    private ApiMapper() {}

    public static UserResponse user(User u) {
        return new UserResponse(
                u.userId, u.username, u.fullName, u.email, u.phone, u.role.roleName, u.status, u.createdAt);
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

//    public static PlayerAnswerResponse answer(PlayerAnswer a) {
//        return new PlayerAnswerResponse(
//                a.playerAnswerId,
//                a.level,
//                a.questionSnapshot,
//                a.chosenAnswerSnapshot,
//                a.correctAnswerSnapshot,
//                a.isCorrect,
//                a.answerTime);
//    }
//
//    public static AnswerResponse answer(Answer a) {
//        return new AnswerResponse(a.answerId, a.answerText, a.isCorrect);
//    }
//
//    public static QuestionResponse question(Question q, List<AnswerResponse> answers) {
//        return new QuestionResponse(
//                q.questionId,
//                q.content,
//                q.difficulty.difficultyId,
//                q.difficulty.levelName,
//                q.category,
//                Objects.toString(q.explanation, ""),
//                answers);
//    }
//
//    public static PrizeResponse prize(Prize p) {
//        return new PrizeResponse(p.currentLevel, p.money);
//    }
//
//    public static DifficultyResponse difficulty(Difficulty d) {
//        return new DifficultyResponse(d.difficultyId, d.levelName);
//    }
//
//    public static RoleResponse role(Role r) {
//        return new RoleResponse(r.roleId, r.roleName);
//    }
//
//    public static void update(Question q, QuestionRequest r) {
//        q.content = r.content().trim();
//        q.category = r.category().trim();
//        q.explanation = r.explanation();
//    }
//
//    public static void update(User u, ProfileRequest r) {
//        u.fullName = r.fullName().trim();
//        u.email = r.email().trim().toLowerCase(Locale.ROOT);
//        u.phone = r.phone();
//    }
//
//    public static Answer answer(Question q, AnswerRequest r) {
//        Answer a = new Answer();
//        a.question = q;
//        a.answerText = r.answerText().trim();
//        a.isCorrect = r.isCorrect();
//        return a;
//    }
}
