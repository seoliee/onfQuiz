package com.onquiz.backend.quiz;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/quiz/questions")
    public List<QuestionDto> questions() {
        return quizService.getRandomQuestions();
    }

    @PostMapping("/quiz/grade")
    public GradeResponse grade(@Valid @RequestBody GradeRequest request) {
        return quizService.grade(request.answer(), request.expectedAnswer());
    }

    @PostMapping("/quiz/sessions")
    public SessionStartResponse startSession() {
        return quizService.startSession();
    }

    @PostMapping("/quiz/sessions/grade")
    public GradeResponse gradeSessionAnswer(@Valid @RequestBody SessionGradeRequest request) {
        return quizService.gradeSessionAnswer(request);
    }

    @GetMapping("/quiz/sessions/{sessionId}/result")
    public QuizResultResponse sessionResult(@PathVariable UUID sessionId) {
        return quizService.getSessionResult(sessionId);
    }
}
