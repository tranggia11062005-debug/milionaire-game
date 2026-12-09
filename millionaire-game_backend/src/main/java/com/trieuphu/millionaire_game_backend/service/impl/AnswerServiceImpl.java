package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.request.AnswerRequest;
import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;
import com.trieuphu.millionaire_game_backend.entity.Answer;
import com.trieuphu.millionaire_game_backend.entity.Question;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.repository.AnswerRepository;
import com.trieuphu.millionaire_game_backend.repository.QuestionRepository;
import com.trieuphu.millionaire_game_backend.service.AnswerService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AnswerServiceImpl implements AnswerService {
    private final AnswerRepository answers;
    private final QuestionRepository questions;

    public AnswerServiceImpl(AnswerRepository answers, QuestionRepository questions) {
        this.answers = answers;
        this.questions = questions;
    }

    @Override
    public AnswerResponse create(Long questionId, AnswerRequest request) {
        Question question = lockQuestion(questionId);
        List<Answer> active = answers.lockActiveForQuestion(questionId);
        validateAnswers(active.size() + 1, countCorrect(active) + (request.isCorrect() ? 1 : 0));
        Answer answer = new Answer();
        answer.question = question;
        answer.answerText = request.answerText().strip();
        answer.isCorrect = request.isCorrect();
        return view(answers.save(answer));
    }

    @Override
    public AnswerResponse update(Long id, AnswerRequest request) {
        List<Answer> active = lockAnswerGroup(id);
        Answer answer = findAnswer(active, id);
        long correct = countCorrect(active) - (answer.isCorrect ? 1 : 0) + (request.isCorrect() ? 1 : 0);
        validateAnswers(active.size(), correct);
        answer.answerText = request.answerText().strip();
        answer.isCorrect = request.isCorrect();
        return view(answer);
    }

    @Override
    public void delete(Long id) {
        List<Answer> active = lockAnswerGroup(id);
        Answer answer = findAnswer(active, id);
        validateAnswers(active.size() - 1, countCorrect(active) - (answer.isCorrect ? 1 : 0));
        answer.active = false;
    }

    private List<Answer> lockAnswerGroup(Long id) {
        Long questionId = answers.findQuestionIdForAnswer(id).orElseThrow(ApiException::missing);
        lockQuestion(questionId);
        return answers.lockActiveForQuestion(questionId);
    }

    private Question lockQuestion(Long id) {
        return questions.lockActiveById(id).orElseThrow(ApiException::missing);
    }

    private static Answer findAnswer(List<Answer> active, Long id) {
        return active.stream().filter(answer -> id.equals(answer.answerId))
                .findFirst().orElseThrow(ApiException::missing);
    }

    private static long countCorrect(List<Answer> active) {
        return active.stream().filter(answer -> answer.isCorrect).count();
    }

    private static void validateAnswers(int count, long correct) {
        if (count < 2 || count > 4) {
            throw ApiException.bad("Câu hỏi phải có từ 2 đến 4 đáp án.");
        }
        if (correct != 1) {
            throw ApiException.bad("Câu hỏi phải có đúng một đáp án chính xác.");
        }
    }

    private static AnswerResponse view(Answer answer) {
        return new AnswerResponse(answer.answerId, answer.answerText, answer.isCorrect);
    }
}
