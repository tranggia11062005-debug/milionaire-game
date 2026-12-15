package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.request.QuestionImportRequest;
import com.trieuphu.millionaire_game_backend.dto.request.QuestionRequest;
import com.trieuphu.millionaire_game_backend.dto.response.ActionResponse;
import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;
import com.trieuphu.millionaire_game_backend.dto.response.DifficultyResponse;
import com.trieuphu.millionaire_game_backend.dto.response.PageResponse;
import com.trieuphu.millionaire_game_backend.dto.response.QuestionResponse;
import com.trieuphu.millionaire_game_backend.service.QuestionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class QuestionController {
    private final QuestionService questions;

    public QuestionController(QuestionService questions) {
        this.questions = questions;
    }

    @GetMapping("/questions")
    ActionResponse<PageResponse<QuestionResponse>> list(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "difficultyId", required = false) Long difficultyId,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return ActionResponse.ok("Đã lấy danh sách câu hỏi.", questions.list(search, difficultyId, category, page, size));
    }

    @GetMapping("/questions/{id}")
    ActionResponse<QuestionResponse> get(@PathVariable("id") Long id) {
        return ActionResponse.ok("Đã lấy câu hỏi.", questions.get(id));
    }

    @GetMapping("/questions/{id}/answers")
    ActionResponse<List<AnswerResponse>> answers(@PathVariable("id") Long id) {
        return ActionResponse.ok("Đã lấy đáp án.", questions.answers(id));
    }

    @GetMapping("/questions/by-level/{level}")
    ActionResponse<?> byLevel(@PathVariable("level") int level,
                      @RequestParam(name = "sessionId", required = false) Long sessionId,
                      Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (admin) {
            return ActionResponse.ok("Đã lấy câu hỏi theo cấp độ.", questions.previewLevel(level));
        }
        return ActionResponse.ok("Đã lấy câu hỏi hiện tại.", questions.currentQuestion(sessionId, level));
    }
    @PostMapping("/questions/import")
    @ResponseStatus(HttpStatus.CREATED)
    ActionResponse<Integer> importQuestions(@Valid @RequestBody QuestionImportRequest request) {
        int count = questions.importQuestions(request.rows());
        return ActionResponse.ok("Đã thêm " + count + " câu hỏi.", count);
    }


    @PostMapping("/questions")
    @ResponseStatus(HttpStatus.CREATED)
    ActionResponse<QuestionResponse> create(@Valid @RequestBody QuestionRequest request) {
        return ActionResponse.ok("Đã thêm câu hỏi.", questions.save(null, request));
    }

    @PutMapping("/questions/{id}")
    ActionResponse<QuestionResponse> update(@PathVariable("id") Long id, @Valid @RequestBody QuestionRequest request) {
        return ActionResponse.ok("Đã cập nhật câu hỏi.", questions.save(id, request));
    }

    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable("id") Long id) {
        questions.delete(id);
    }

    @GetMapping("/difficulties")
    ActionResponse<List<DifficultyResponse>> difficulties() {
        return ActionResponse.ok("Đã lấy các mức độ.", questions.difficulties());
    }
}
