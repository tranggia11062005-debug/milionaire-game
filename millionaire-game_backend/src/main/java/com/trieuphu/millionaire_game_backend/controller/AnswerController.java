package com.trieuphu.millionaire_game_backend.controller;

import com.trieuphu.millionaire_game_backend.dto.request.AnswerRequest;
import com.trieuphu.millionaire_game_backend.dto.response.AnswerResponse;
import com.trieuphu.millionaire_game_backend.service.AnswerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AnswerController {
    private final AnswerService answers;

    public AnswerController(AnswerService answers) {
        this.answers = answers;
    }

    @PostMapping("/questions/{questionId}/answers")
    @ResponseStatus(HttpStatus.CREATED)
    Result create(@PathVariable("questionId") Long questionId, @Valid @RequestBody AnswerRequest request) {
        return new Result(true, "Đã thêm đáp án.", answers.create(questionId, request));
    }

    @PutMapping("/answers/{id}")
    Result update(@PathVariable("id") Long id, @Valid @RequestBody AnswerRequest request) {
        return new Result(true, "Đã cập nhật đáp án.", answers.update(id, request));
    }

    @DeleteMapping("/answers/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable("id") Long id) {
        answers.delete(id);
    }

    record Result(boolean success, String message, AnswerResponse data) {}
}
