package com.trieuphu.millionaire_game_backend.service;

import com.trieuphu.millionaire_game_backend.dto.request.AnswerRequest;
import com.trieuphu.millionaire_game_backend.dto.request.QuestionRequest;
import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;
import com.trieuphu.millionaire_game_backend.dto.response.DifficultyResponse;
import com.trieuphu.millionaire_game_backend.dto.response.PageResponse;
import com.trieuphu.millionaire_game_backend.dto.response.QuestionResponse;
import com.trieuphu.millionaire_game_backend.entity.Answer;
import com.trieuphu.millionaire_game_backend.entity.Question;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.repository.AnswerRepository;
import com.trieuphu.millionaire_game_backend.repository.DifficultyRepository;
import com.trieuphu.millionaire_game_backend.repository.QuestionRepository;
import com.trieuphu.millionaire_game_backend.specification.QuestionSpecification;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class QuestionService {
    private final QuestionRepository questions;
    private final AnswerRepository answers;
    private final DifficultyRepository difficulties;

    public QuestionService(QuestionRepository questions, AnswerRepository answers, DifficultyRepository difficulties) {
        this.questions = questions;
        this.answers = answers;
        this.difficulties = difficulties;
    }

    public PageResponse<QuestionResponse> list(String search, Long difficultyId, String category, int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw ApiException.bad("Trang phải từ 0 và kích thước trang từ 1 đến 100.");
        }
        if ((search != null && search.length() > 100) || (category != null && category.length() > 100)) {
            throw ApiException.bad("Từ khóa hoặc danh mục chỉ được tối đa 100 ký tự.");
        }
        var result = questions.findAll(QuestionSpecification.filter(search, difficultyId, category),
                PageRequest.of(page, size, Sort.by("questionId").descending()));
        var questionIds = result.getContent().stream().map(q -> q.questionId).toList();
        var answersByQuestion = answers.findByQuestionQuestionIdInAndActiveTrueOrderByAnswerId(questionIds)
                .stream().collect(Collectors.groupingBy(a -> a.question.questionId,
                        Collectors.mapping(QuestionService::answerView, Collectors.toList())));
        var content = result.getContent().stream()
                .map(q -> view(q, answersByQuestion.getOrDefault(q.questionId, List.of())))
                .toList();
        return new PageResponse<>(content, result.getTotalElements(), result.getTotalPages(), result.getNumber());
    }

    public QuestionResponse get(Long id) {
        return view(questions.findById(id).filter(q -> q.active).orElseThrow(ApiException::missing));
    }

    public List<DifficultyResponse> difficulties() {
        return difficulties.findAll(Sort.by("difficultyId")).stream()
                .map(d -> new DifficultyResponse(d.difficultyId, d.levelName)).toList();
    }

    @Transactional
    public QuestionResponse save(Long id, QuestionRequest request) {
        if (request.answers().stream().filter(AnswerRequest::isCorrect).count() != 1) {
            throw ApiException.bad("Câu hỏi phải có đúng một đáp án chính xác.");
        }
        Question question = id == null ? new Question() : lock(id);
        question.difficulty = difficulties.findById(request.difficultyId())
                .orElseThrow(() -> ApiException.bad("Mức độ không hợp lệ."));
        question.content = request.content().strip();
        question.category = request.category().strip();
        question.explanation = request.explanation();
        questions.save(question);

        // Retain old answer rows so later game records can still reference them.
        if (id != null) {
            answers.findByQuestionQuestionIdAndActiveTrueOrderByAnswerId(id)
                    .forEach(answer -> answer.active = false);
        }
        var updated = answers.saveAll(request.answers().stream().map(input -> {
            Answer answer = new Answer();
            answer.question = question;
            answer.answerText = input.answerText().strip();
            answer.isCorrect = input.isCorrect();
            return answer;
        }).toList());
        return view(question, updated.stream().map(QuestionService::answerView).toList());
    }

    @Transactional
    public void delete(Long id) {
        lock(id).active = false;
    }

    private Question lock(Long id) {
        return questions.lockActiveById(id).orElseThrow(ApiException::missing);
    }

    private QuestionResponse view(Question question) {
        var active = answers.findByQuestionQuestionIdAndActiveTrueOrderByAnswerId(question.questionId);
        return view(question, active.stream().map(QuestionService::answerView).toList());
    }

    private static QuestionResponse view(Question q, List<AnswerResponse> activeAnswers) {
        return new QuestionResponse(q.questionId, q.content, q.difficulty.difficultyId,
                q.difficulty.levelName, q.category, Objects.toString(q.explanation, ""), activeAnswers);
    }

    private static AnswerResponse answerView(Answer answer) {
        return new AnswerResponse(answer.answerId, answer.answerText, answer.isCorrect);
    }
}
