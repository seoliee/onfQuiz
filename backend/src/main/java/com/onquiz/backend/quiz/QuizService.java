package com.onquiz.backend.quiz;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class QuizService {

    private static final int QUIZ_SIZE = 5;

    private final QuizQuestionRepository questionRepository;
    private final QuizSessionRepository sessionRepository;
    private final QuizSessionQuestionRepository sessionQuestionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final AnswerGrader answerGrader;

    public QuizService(
            QuizQuestionRepository questionRepository,
            QuizSessionRepository sessionRepository,
            QuizSessionQuestionRepository sessionQuestionRepository,
            QuizAttemptRepository attemptRepository,
            AnswerGrader answerGrader
    ) {
        this.questionRepository = questionRepository;
        this.sessionRepository = sessionRepository;
        this.sessionQuestionRepository = sessionQuestionRepository;
        this.attemptRepository = attemptRepository;
        this.answerGrader = answerGrader;
    }

    public List<QuestionDto> getRandomQuestions() {
        return chooseRandomQuestions(QUIZ_SIZE).stream()
                .map(this::toQuestionDto)
                .toList();
    }

    public GradeResponse grade(String answer, String expectedAnswer) {
        return answerGrader.grade(answer, expectedAnswer);
    }

    @Transactional
    public SessionStartResponse startSession() {
        List<QuizQuestion> selectedQuestions = chooseRandomQuestions(QUIZ_SIZE);
        QuizSession session = sessionRepository.save(new QuizSession(UUID.randomUUID(), selectedQuestions.size()));

        List<QuizSessionQuestion> sessionQuestions = new ArrayList<>();
        List<PublicQuestionDto> questions = new ArrayList<>();

        for (int index = 0; index < selectedQuestions.size(); index++) {
            QuizQuestion question = selectedQuestions.get(index);
            int order = index + 1;
            sessionQuestions.add(new QuizSessionQuestion(session, question, order));
            questions.add(toPublicQuestionDto(question));
        }

        sessionQuestionRepository.saveAll(sessionQuestions);

        return new SessionStartResponse(session.getId(), questions);
    }

    @Transactional
    public GradeResponse gradeSessionAnswer(SessionGradeRequest request) {
        QuizSession session = sessionRepository.findById(request.sessionId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "session not found"));

        QuizSessionQuestion sessionQuestion = sessionQuestionRepository
                .findBySession_IdAndQuestion_IdAndQuestionOrder(
                        request.sessionId(),
                        request.questionId(),
                        request.questionOrder()
                )
                .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "question does not belong to this session"));

        GradeResponse result = answerGrader.grade(request.givenAnswer(), sessionQuestion.getQuestion().getAnswer());

        QuizAttempt attempt = attemptRepository.findBySession_IdAndQuestionOrder(
                        request.sessionId(),
                        request.questionOrder()
                )
                .orElseGet(() -> new QuizAttempt(session, sessionQuestion.getQuestion(), request.questionOrder()));

        attempt.applyResult(request.givenAnswer(), result);
        attemptRepository.save(attempt);

        refreshSessionStats(session);

        return result;
    }

    public QuizResultResponse getSessionResult(UUID sessionId) {
        QuizSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "session not found"));

        List<QuizSessionQuestion> sessionQuestions = sessionQuestionRepository
                .findBySession_IdOrderByQuestionOrder(sessionId);
        List<QuizAttempt> attempts = attemptRepository.findBySession_IdOrderByQuestionOrder(sessionId);
        Map<Integer, QuizAttempt> attemptsByOrder = attempts.stream()
                .collect(Collectors.toMap(QuizAttempt::getQuestionOrder, Function.identity()));

        List<QuizAttemptResultDto> resultRows = sessionQuestions.stream()
                .sorted(Comparator.comparingInt(QuizSessionQuestion::getQuestionOrder))
                .map(sessionQuestion -> {
                    QuizQuestion question = sessionQuestion.getQuestion();
                    QuizAttempt attempt = attemptsByOrder.get(sessionQuestion.getQuestionOrder());

                    return new QuizAttemptResultDto(
                            question.getId(),
                            sessionQuestion.getQuestionOrder(),
                            question.getContentTitle(),
                            question.getPrompt(),
                            attempt != null ? attempt.getGivenAnswer() : "",
                            question.getAnswer(),
                            attempt != null ? attempt.getSimilarity() : 0,
                            attempt != null ? attempt.getJudgement() : Judgement.WRONG,
                            attempt != null ? attempt.getScore() : 0,
                            question.getImageUrl(),
                            question.getClipUrl(),
                            question.getYoutubeUrl(),
                            question.getTimestampSeconds()
                    );
                })
                .toList();

        return new QuizResultResponse(
                session.getId(),
                session.getTotalQuestions(),
                session.getCorrectCount(),
                session.getCloseCount(),
                session.getWrongCount(),
                resultRows
        );
    }

    private List<QuizQuestion> chooseRandomQuestions(int requiredCount) {
        List<QuizQuestion> activeQuestions = new ArrayList<>(questionRepository.findByActiveTrue());

        if (activeQuestions.size() < requiredCount) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "At least " + requiredCount + " active questions are required"
            );
        }

        Collections.shuffle(activeQuestions);
        return activeQuestions.subList(0, requiredCount);
    }

    private void refreshSessionStats(QuizSession session) {
        List<QuizAttempt> attempts = attemptRepository.findBySession_IdOrderByQuestionOrder(session.getId());
        long correctCount = attempts.stream().filter(attempt -> attempt.getJudgement() == Judgement.CORRECT).count();
        long closeCount = attempts.stream().filter(attempt -> attempt.getJudgement() == Judgement.CLOSE).count();
        long wrongCount = attempts.stream().filter(attempt -> attempt.getJudgement() == Judgement.WRONG).count();

        session.setCorrectCount((int) correctCount);
        session.setCloseCount((int) closeCount);
        session.setWrongCount((int) wrongCount);
        session.setFinishedAt(attempts.size() >= session.getTotalQuestions() ? OffsetDateTime.now() : null);
        sessionRepository.save(session);
    }

    private QuestionDto toQuestionDto(QuizQuestion question) {
        return new QuestionDto(
                question.getId(),
                question.getPrompt(),
                question.getAnswer(),
                question.getImageUrl(),
                question.getClipUrl(),
                question.getTimestampSeconds(),
                question.getContentTitle(),
                question.getYoutubeUrl(),
                question.getMemberName(),
                question.getSourceType()
        );
    }

    private PublicQuestionDto toPublicQuestionDto(QuizQuestion question) {
        return new PublicQuestionDto(
                question.getId(),
                question.getPrompt(),
                question.getImageUrl(),
                question.getClipUrl(),
                question.getTimestampSeconds(),
                question.getContentTitle(),
                question.getYoutubeUrl(),
                question.getMemberName(),
                question.getSourceType()
        );
    }
}
