package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.request.AnswerRequest;
import com.trieuphu.millionaire_game_backend.dto.request.QuestionImportRequest;
import com.trieuphu.millionaire_game_backend.dto.request.QuestionRequest;
import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;
import com.trieuphu.millionaire_game_backend.dto.response.DifficultyResponse;
import com.trieuphu.millionaire_game_backend.dto.response.PageResponse;
import com.trieuphu.millionaire_game_backend.dto.response.PlayerQuestionResponse;
import com.trieuphu.millionaire_game_backend.dto.response.QuestionResponse;
import com.trieuphu.millionaire_game_backend.entity.Question;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.mapper.ApiMapper;
import com.trieuphu.millionaire_game_backend.repository.AnswerRepository;
import com.trieuphu.millionaire_game_backend.repository.DifficultyRepository;
import com.trieuphu.millionaire_game_backend.repository.QuestionRepository;
import com.trieuphu.millionaire_game_backend.repository.SessionQuestionRepository;
import com.trieuphu.millionaire_game_backend.service.CurrentUser;
import com.trieuphu.millionaire_game_backend.service.QuestionService;
import com.trieuphu.millionaire_game_backend.specification.QuestionSpecification;

import java.util.*;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@Transactional(readOnly = true)
public class QuestionServiceImpl implements QuestionService {
    private final QuestionRepository questions;
    private final AnswerRepository answers;
    private final DifficultyRepository difficulties;

    private final SessionQuestionRepository sessionQuestions;
    private final CurrentUser currentUser;
    private final ObjectMapper json;

    public QuestionServiceImpl(QuestionRepository questions, AnswerRepository answers, DifficultyRepository difficulties,
                               SessionQuestionRepository sessionQuestions, CurrentUser currentUser, ObjectMapper json) {
        this.questions = questions;
        this.answers = answers;
        this.difficulties = difficulties;
        this.sessionQuestions = sessionQuestions;
        this.currentUser = currentUser;
        this.json = json;
    }

    @Override
    public PageResponse<QuestionResponse> list(String search, Long difficultyId, String category, int page, int size) {
        Pagination.validate(page, size);
        if ((search != null && search.length() > 100) || (category != null && category.length() > 100)) {
            throw ApiException.bad("Từ khóa hoặc danh mục chỉ được tối đa 100 ký tự.");
        }
        var result = questions.findAll(QuestionSpecification.filter(search, difficultyId, category),
                PageRequest.of(page, size, Sort.by("questionId").descending()));
        var questionIds = result.getContent().stream().map(q -> q.questionId).toList();
        Map<Long, List<AnswerResponse>> answersByQuestion = questionIds.isEmpty() ? Map.of()
                : answers.findByQuestionQuestionIdInAndActiveTrueOrderByAnswerId(questionIds)
                        .stream().collect(Collectors.groupingBy(a -> a.question.questionId,
                                Collectors.mapping(ApiMapper::answer, Collectors.toList())));
        return PageResponse.from(result.map(q -> view(q, answersByQuestion.getOrDefault(q.questionId, List.of()))));
    }

    @Override
    public QuestionResponse get(Long id) {
        return view(findActive(id));
    }

    @Override
    public List<AnswerResponse> answers(Long id) {
        findActive(id);
        return activeAnswers(id);
    }

    @Override
    public QuestionResponse previewLevel(int level) {
        validateLevel(level);
        String difficulty = level <= 5 ? "Dễ" : level <= 10 ? "Trung bình" : "Khó";
        return view(questions.findFirstByActiveTrueAndDifficultyLevelNameOrderByQuestionIdAsc(difficulty)
                .orElseThrow(ApiException::missing));
    }

    @Override
    public PlayerQuestionResponse currentQuestion(Long sessionId, int level) {
        validateLevel(level);
        if (sessionId == null || sessionId < 1) {
            throw ApiException.bad("Cần cung cấp sessionId hợp lệ.");
        }
        var question = sessionQuestions.findCurrent(sessionId, currentUser.id(), level)
                .orElseThrow(ApiException::missing);
        return new PlayerQuestionResponse(question.question.questionId, level, question.contentSnapshot,
                readChoices(question.playableAnswers()));
    }

    @Override
    public List<DifficultyResponse> difficulties() {
        return difficulties.findAll(Sort.by("difficultyId")).stream()
                .map(d -> new DifficultyResponse(d.difficultyId, d.levelName)).toList();
    }

    @Transactional
    @Override
    public QuestionResponse save(Long id, QuestionRequest request) {
        AnswerRules.requireSingleCorrect(request.answers().stream().filter(AnswerRequest::isCorrect).count());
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
        var updated = answers.saveAll(request.answers().stream().map(input -> ApiMapper.newAnswer(question, input)).toList());
        return view(question, updated.stream().map(ApiMapper::answer).toList());
    }

    @Override
    @Transactional
    public int importQuestions(List<QuestionImportRequest.Row> rows) {
        var levels = difficulties.findAll().stream().map(d -> d.difficultyId).collect(Collectors.toSet());
        var contents = new HashSet<String>();
        for (QuestionImportRequest.Row row : rows) {
            var input = row.question();
            String prefix = "Dòng " + row.line() + ": ";
            if (!levels.contains(input.difficultyId())) {
                throw ApiException.bad(prefix + "mức độ không hợp lệ.");
            }
            if (!AnswerRules.hasSingleCorrect(input.answers().stream().filter(AnswerRequest::isCorrect).count())
                    || input.answers().stream().map(a -> a.answerText().strip().toLowerCase(Locale.ROOT))
                    .distinct().count() != input.answers().size()) {
                throw ApiException.bad(prefix + "các đáp án phải khác nhau và chỉ có một đáp án đúng.");
            }
            if (!contents.add(input.content().strip().toLowerCase(Locale.ROOT))) {
                throw ApiException.bad(prefix + "câu hỏi trùng trong tệp.");
            }
        }
        var existing = questions.existingContents(contents);
        for (QuestionImportRequest.Row row : rows) {
            if (existing.contains(row.question().content().strip().toLowerCase(Locale.ROOT))) {
                throw ApiException.conflict("Dòng " + row.line() + ": câu hỏi đã có trong ngân hàng.");
            }
        }
        for (QuestionImportRequest.Row row : rows) {
            save(null, row.question());
        }
        return rows.size();
    }

    @Transactional
    @Override
    public void delete(Long id) {
        lock(id).active = false;
    }

    private Question lock(Long id) {
        return questions.lockActiveById(id).orElseThrow(ApiException::missing);
    }

    private Question findActive(Long id) {
        return questions.findByQuestionIdAndActiveTrue(id).orElseThrow(ApiException::missing);
    }

    private static void validateLevel(int level) {
        if (level < 1 || level > 15) {
            throw ApiException.bad("Cấp độ câu hỏi phải từ 1 đến 15.");
        }
    }

    private List<PlayerQuestionResponse.Choice> readChoices(String snapshot) {
        try {
            JsonNode nodes = json.readTree(snapshot);
            if (nodes.isArray()) {
                var choices = new ArrayList<PlayerQuestionResponse.Choice>();
                for (JsonNode node : nodes) {
                    var id = node.path("answerId");
                    var text = node.path("answerText");
                    if (!id.isIntegralNumber() || !id.canConvertToLong() || !text.isString()) {
                        throw invalidSnapshot();
                    }
                    choices.add(new PlayerQuestionResponse.Choice(id.asLong(), text.asText()));
                }
                if (AnswerRules.hasValidCount(choices.size())) {
                    return choices;
                }
            }
        } catch (JacksonException exception) {
            throw invalidSnapshot();
        }
        throw invalidSnapshot();
    }

    private static ApiException invalidSnapshot() {
        return ApiException.conflict("Dữ liệu câu hỏi của phiên chơi không hợp lệ.");
    }

    private List<AnswerResponse> activeAnswers(Long id) {
        return answers.findByQuestionQuestionIdAndActiveTrueOrderByAnswerId(id).stream()
                .map(ApiMapper::answer).toList();
    }

    private QuestionResponse view(Question question) {
        return view(question, activeAnswers(question.questionId));
    }

    private static QuestionResponse view(Question q, List<AnswerResponse> activeAnswers) {
        return new QuestionResponse(q.questionId, q.content, q.difficulty.difficultyId,
                q.difficulty.levelName, q.category, Objects.toString(q.explanation, ""), activeAnswers);
    }

}
