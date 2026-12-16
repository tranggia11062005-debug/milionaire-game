package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.dto.request.AnswerRequest;
import com.trieuphu.millionaire_game_backend.dto.request.QuestionImportRequest.Row;
import com.trieuphu.millionaire_game_backend.dto.request.QuestionRequest;
import com.trieuphu.millionaire_game_backend.entity.Answer;
import com.trieuphu.millionaire_game_backend.entity.Difficulty;
import com.trieuphu.millionaire_game_backend.entity.Question;
import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.repository.AnswerRepository;
import com.trieuphu.millionaire_game_backend.repository.DifficultyRepository;
import com.trieuphu.millionaire_game_backend.repository.QuestionRepository;
import com.trieuphu.millionaire_game_backend.repository.SessionQuestionRepository;
import com.trieuphu.millionaire_game_backend.service.CurrentUser;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {
    @Mock QuestionRepository questions;
    @Mock AnswerRepository answers;
    @Mock DifficultyRepository difficulties;
    @Mock SessionQuestionRepository sessionQuestions;
    @Mock CurrentUser actor;

    private final Difficulty easy = new Difficulty();
    private QuestionServiceImpl service;

    @BeforeEach
    void setUp() {
        easy.difficultyId = 1L;
        easy.levelName = "Dễ";
        service = new QuestionServiceImpl(questions, answers, difficulties, sessionQuestions, actor, new ObjectMapper());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void editRequiresExactlyOneCorrectAnswer(boolean correct) {
        var invalid = new QuestionRequest("Câu hỏi", 1L, "Toán", "", List.of(
                new AnswerRequest("Một", correct), new AnswerRequest("Hai", correct)));

        assertThatThrownBy(() -> service.save(17L, invalid))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.status).isEqualTo(HttpStatus.BAD_REQUEST));
        verifyNoInteractions(questions, answers, difficulties);
    }

    @Test
    void editReplacesActiveOptionsAndRetainsOldAnswerRows() {
        var question = new Question();
        question.questionId = 17L;
        var oldAnswer = new Answer();
        oldAnswer.active = true;
        when(questions.lockActiveById(17L)).thenReturn(Optional.of(question));
        when(difficulties.findById(1L)).thenReturn(Optional.of(easy));
        when(answers.findByQuestionQuestionIdAndActiveTrueOrderByAnswerId(17L)).thenReturn(List.of(oldAnswer));
        when(answers.saveAll(any())).thenAnswer(call -> call.getArgument(0));

        var result = service.save(17L, valid("  Nội dung mới  "));

        assertThat(question.content).isEqualTo("Nội dung mới");
        assertThat(oldAnswer.active).isFalse();
        assertThat(result.answers()).hasSize(2);
        assertThat(result.answers().get(1).isCorrect()).isTrue();
        verify(questions).save(question);
        verify(answers, never()).delete(any(Answer.class));
    }

    @Test
    void importRejectsRepeatedContentBeforeWritingAnyRows() {
        when(difficulties.findAll()).thenReturn(List.of(easy));
        var rows = List.of(new Row(2, valid("Câu hỏi A")), new Row(3, valid(" câu hỏi a ")));

        assertThatThrownBy(() -> service.importQuestions(rows))
                .isInstanceOfSatisfying(ApiException.class, e -> {
                    assertThat(e.status).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(e.getMessage()).contains("Dòng 3");
                });
        verifyNoInteractions(questions, answers);
    }

    @Test
    void importRejectsExistingQuestionBeforeWritingEarlierValidRow() {
        when(difficulties.findAll()).thenReturn(List.of(easy));
        when(questions.existingContents(Set.of("câu hỏi a", "câu hỏi b"))).thenReturn(Set.of("câu hỏi b"));
        var rows = List.of(new Row(2, valid("Câu hỏi A")), new Row(3, valid("Câu hỏi B")));

        assertThatThrownBy(() -> service.importQuestions(rows))
                .isInstanceOfSatisfying(ApiException.class, e -> {
                    assertThat(e.status).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(e.getMessage()).contains("Dòng 3");
                });
        verify(questions, never()).save(any(Question.class));
        verifyNoInteractions(answers);
    }

    private QuestionRequest valid(String content) {
        return new QuestionRequest(content, 1L, "Toán", "", List.of(
                new AnswerRequest("Một", false), new AnswerRequest("Hai", true)));
    }
}
