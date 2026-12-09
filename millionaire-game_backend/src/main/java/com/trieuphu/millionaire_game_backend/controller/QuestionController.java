package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.request.QuestionRequest;
import com.trieuphu.millionaire_game_backend.dto.response.DifficultyResponse;
import com.trieuphu.millionaire_game_backend.dto.response.PageResponse;
import com.trieuphu.millionaire_game_backend.dto.response.QuestionResponse;
import com.trieuphu.millionaire_game_backend.service.QuestionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class QuestionController {
    private final QuestionService questions;

    public QuestionController(QuestionService questions) {
        this.questions = questions;
    }

    @GetMapping("/questions")
    Result<PageResponse<QuestionResponse>> list(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "difficultyId", required = false) Long difficultyId,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return new Result<>(true, "Đã lấy danh sách câu hỏi.", questions.list(search, difficultyId, category, page, size));
    }

    @GetMapping("/questions/{id}")
    Result<QuestionResponse> get(@PathVariable("id") Long id) {
        return new Result<>(true, "Đã lấy câu hỏi.", questions.get(id));
    }

    @PostMapping("/questions")
    @ResponseStatus(HttpStatus.CREATED)
    Result<QuestionResponse> create(@Valid @RequestBody QuestionRequest request) {
        return new Result<>(true, "Đã thêm câu hỏi.", questions.save(null, request));
    }

    @PutMapping("/questions/{id}")
    Result<QuestionResponse> update(@PathVariable("id") Long id, @Valid @RequestBody QuestionRequest request) {
        return new Result<>(true, "Đã cập nhật câu hỏi.", questions.save(id, request));
    }

    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable("id") Long id) {
        questions.delete(id);
    }

    @GetMapping("/difficulties")
    Result<List<DifficultyResponse>> difficulties() {
        return new Result<>(true, "Đã lấy các mức độ.", questions.difficulties());
    }

    record Result<T>(boolean success, String message, T data) {}
}
