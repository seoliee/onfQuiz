import { useEffect, useState } from "react";
import { evaluateAnswer, fetchQuestions } from "./api";
import type { EvaluationResult, QuizQuestion } from "./types";

type Screen = "home" | "quiz" | "result" | "share";
type ShareVariant = "A" | "B" | "C" | "D";

type AnswerRecord = {
  given: string;
  result: EvaluationResult;
};

const SHARE_VARIANTS: ShareVariant[] = ["A", "B", "C", "D"];
const HOME_SCENE_PREVIEW_IMAGE = "/scene-preview.jpg";

const PLACEHOLDER_IMAGE =
  'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 800 600"><defs><linearGradient id="g" x1="0" x2="1" y1="0" y2="1"><stop stop-color="%23d8e8c6"/><stop offset="1" stop-color="%23fbf8ee"/></linearGradient></defs><rect width="800" height="600" fill="url(%23g)"/><circle cx="630" cy="120" r="120" fill="%23ecd39f" fill-opacity="0.55"/><circle cx="180" cy="470" r="150" fill="%23bfd8a7" fill-opacity="0.6"/><text x="50%25" y="46%25" text-anchor="middle" fill="%235f7a46" font-size="34" font-family="Pretendard, Arial, sans-serif" font-weight="700">ONF QUIZ</text><text x="50%25" y="54%25" text-anchor="middle" fill="%238b7d73" font-size="20" font-family="Pretendard, Arial, sans-serif">SCENE PREVIEW</text></svg>';

const DEMO_QUESTIONS: QuizQuestion[] = [
  {
    id: 1,
    prompt: "효진이 장면을 보며 다음에 이어질 대사를 맞혀보세요.",
    answer: "우리 이 장면 진짜 기억나지?",
    imageUrl: PLACEHOLDER_IMAGE,
    clipUrl: "",
    timestamp: 74,
    contentTitle: "ONF 자체 콘텐츠 EP.1",
    youtubeUrl: "https://www.youtube.com/results?search_query=ONF"
  },
  {
    id: 2,
    prompt: "와이엇이 분위기를 띄운 뒤 이어진 한마디는 무엇일까요?",
    answer: "이건 진짜 못 참지.",
    imageUrl: PLACEHOLDER_IMAGE,
    clipUrl: "",
    timestamp: 138,
    contentTitle: "비하인드 클립",
    youtubeUrl: "https://www.youtube.com/results?search_query=ONF"
  },
  {
    id: 3,
    prompt: "이션이 웃으면서 덧붙인 대사를 떠올려보세요.",
    answer: "그래도 결국 해내잖아 우리.",
    imageUrl: PLACEHOLDER_IMAGE,
    clipUrl: "",
    timestamp: 203,
    contentTitle: "예능 출연 영상",
    youtubeUrl: "https://www.youtube.com/results?search_query=ONF"
  }
];

function formatTimestamp(seconds: number) {
  const minutes = Math.floor(seconds / 60);
  const remainder = seconds % 60;
  return `${minutes}:${String(remainder).padStart(2, "0")}`;
}

function getJudgementMeta(judgement?: EvaluationResult["judgement"]) {
  switch (judgement) {
    case "CORRECT":
      return {
        label: "정답",
        shortLabel: "정답",
        accentClass: "is-correct",
        icon: "●",
        message: "기억하고 계셨어요. 딱 맞는 답이에요!"
      };
    case "CLOSE":
      return {
        label: "아깝게 비슷",
        shortLabel: "아깝",
        accentClass: "is-close",
        icon: "▲",
        message: "거의 맞았어요. 정답과 아주 가까워요!"
      };
    default:
      return {
        label: "오답",
        shortLabel: "오답",
        accentClass: "is-wrong",
        icon: "■",
        message: "괜찮아요. 다음 문제에서 다시 맞혀봐요."
      };
  }
}

function App() {
  const [screen, setScreen] = useState<Screen>("home");
  const [shareVariant, setShareVariant] = useState<ShareVariant>("A");
  const [questions, setQuestions] = useState<QuizQuestion[]>([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [answer, setAnswer] = useState("");
  const [records, setRecords] = useState<AnswerRecord[]>([]);
  const [feedback, setFeedback] = useState<AnswerRecord | null>(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [shareMessage, setShareMessage] = useState("");
  const [isDemoMode, setIsDemoMode] = useState(false);

  useEffect(() => {
    const load = async () => {
      try {
        const data = await fetchQuestions();
        setQuestions(data);
        setError("");
        setIsDemoMode(false);
      } catch (loadError) {
        setQuestions(DEMO_QUESTIONS);
        setIsDemoMode(true);
        setError(
          loadError instanceof Error
            ? `${loadError.message} 데모 문제로 미리보기를 표시하고 있어요.`
            : "초기 데이터를 불러오지 못해 데모 문제로 미리보기를 표시하고 있어요."
        );
      } finally {
        setLoading(false);
      }
    };

    void load();
  }, []);

  const totalQuestions = questions.length;
  const currentQuestion = questions[currentIndex];
  const questionNumber = currentIndex + 1;
  const progressPct =
    totalQuestions === 0
      ? 0
      : Math.round(((currentIndex + (feedback ? 1 : 0)) / totalQuestions) * 100);

  const correctCount = records.filter(
    (record) => record.result.judgement === "CORRECT"
  ).length;
  const closeCount = records.filter(
    (record) => record.result.judgement === "CLOSE"
  ).length;
  const wrongCount = records.filter(
    (record) => record.result.judgement === "WRONG"
  ).length;

  const resetQuizState = (nextScreen: Screen) => {
    setScreen(nextScreen);
    setCurrentIndex(0);
    setAnswer("");
    setRecords([]);
    setFeedback(null);
    setShareMessage("");
  };

  const handleStart = () => {
    resetQuizState("quiz");
  };

  const handleGoHome = () => {
    resetQuizState("home");
  };

  const handleRetry = () => {
    resetQuizState("quiz");
  };

  const handleSubmit = async () => {
    if (!currentQuestion || !answer.trim() || feedback) {
      return;
    }

    setSubmitting(true);
    setError("");

    try {
      const result = await evaluateAnswer({
        answer,
        expectedAnswer: currentQuestion.answer
      });
      const nextRecord = { given: answer.trim(), result };
      setRecords((prev) => [...prev, nextRecord]);
      setFeedback(nextRecord);
    } catch (submitError) {
      setError(
        submitError instanceof Error
          ? submitError.message
          : "답안을 채점하지 못했습니다."
      );
    } finally {
      setSubmitting(false);
    }
  };

  const handleNext = () => {
    if (!feedback) {
      return;
    }

    if (currentIndex === totalQuestions - 1) {
      setScreen("result");
      setFeedback(null);
      setAnswer("");
      return;
    }

    setCurrentIndex((prev) => prev + 1);
    setAnswer("");
    setFeedback(null);
  };

  const handleShare = async () => {
    const text = `ONF 대사 퀴즈에서 ${correctCount}문제 정답! 같이 도전해볼래?`;

    try {
      if (navigator.share) {
        await navigator.share({
          title: "ONF 대사 퀴즈",
          text,
          url: window.location.href
        });
        setShareMessage("공유 창을 열었어요.");
        return;
      }

      await navigator.clipboard.writeText(`${text} ${window.location.href}`);
      setShareMessage("공유 문구를 클립보드에 복사했어요.");
    } catch {
      setShareMessage("공유를 완료하지 못했어요.");
    }
  };

  const currentMeta = getJudgementMeta(feedback?.result.judgement);
  const shareCardClass = `share-card share-variant-${shareVariant.toLowerCase()}`;

  return (
    <div className="page-shell">
      <div className="mobile-frame">
        {screen === "home" ? (
          <section className="screen screen-home">
            <div className="hero-block">
              <span className="pill">ONF QUIZ</span>
              <h1>
                그 장면,
                <br />
                그 다음 대사 기억하고 계세요?
              </h1>
              <p>
                ONF 공식 콘텐츠 속 명장면을 보고
                <br />
                이어지는 대사를 맞혀보는 퀴즈예요.
              </p>
            </div>

            <div className="poster-card placeholder-card">
              <img
                src={HOME_SCENE_PREVIEW_IMAGE}
                alt="ONF scene preview"
                className="poster-image"
              />
            </div>

            <div className="soft-card">
              <h2>퀴즈 규칙</h2>
              <div className="rule-list">
                <div className="rule-item">
                  <span className="rule-badge">1</span>
                  <p>총 5문제, 제한 시간 없이 편하게 풀 수 있어요.</p>
                </div>
                <div className="rule-item">
                  <span className="rule-badge">2</span>
                  <p>정답과 아주 비슷하면 아깝게 비슷으로 인정돼요.</p>
                </div>
                <div className="rule-item">
                  <span className="rule-badge">3</span>
                  <p>끝나면 결과 카드와 원본 영상도 한 번에 확인할 수 있어요.</p>
                </div>
              </div>
            </div>

            <div className="soft-card">
              <h2>이렇게 플레이해요</h2>
              <div className="steps-row">
                <div className="step-item">
                  <span className="step-dot">1</span>
                  <p>장면 보기</p>
                </div>
                <div className="step-item">
                  <span className="step-dot">2</span>
                  <p>대사 입력</p>
                </div>
                <div className="step-item">
                  <span className="step-dot">3</span>
                  <p>결과 확인</p>
                </div>
              </div>
            </div>

            <button
              className="primary-button primary-button-full"
              onClick={handleStart}
              disabled={loading || totalQuestions === 0}
            >
              {loading ? "문제를 불러오는 중..." : "퀴즈 시작하기"}
            </button>

            {isDemoMode ? (
              <p className="inline-note">현재는 데모 문제 기준으로 화면을 미리보기 중이에요.</p>
            ) : null}
          </section>
        ) : null}

        {screen === "quiz" && currentQuestion ? (
          <section className="screen screen-quiz">
            <div className="top-bar">
              <button className="icon-button" onClick={handleGoHome}>
                ←
              </button>
              <div className="progress-area">
                <div className="progress-meta">
                  <span>
                    {questionNumber} / {totalQuestions}
                  </span>
                  <span>{progressPct}%</span>
                </div>
                <div className="progress-track">
                  <div
                    className="progress-fill"
                    style={{ width: `${progressPct}%` }}
                  />
                </div>
              </div>
            </div>

            <div className="quiz-visual">
              <span className="source-pill">{currentQuestion.contentTitle}</span>
              {currentQuestion.clipUrl ? (
                <video
                  src={currentQuestion.clipUrl}
                  className="quiz-media"
                  controls
                  playsInline
                  preload="metadata"
                />
              ) : (
                <img
                  src={currentQuestion.imageUrl}
                  alt={currentQuestion.prompt}
                  className="quiz-media"
                />
              )}
            </div>

            <div className="question-block">
              <p className="question-label">Q{questionNumber}. 다음 대사는?</p>
              <h2>{currentQuestion.prompt}</h2>
            </div>

            <div className="answer-block">
              <textarea
                value={answer}
                onChange={(event) => setAnswer(event.target.value)}
                onKeyDown={(event) => {
                  if (event.key === "Enter" && !event.shiftKey) {
                    event.preventDefault();
                    if (feedback) {
                      handleNext();
                    } else {
                      void handleSubmit();
                    }
                  }
                }}
                disabled={submitting || Boolean(feedback)}
                placeholder="다음 대사를 입력해보세요"
                rows={4}
              />
            </div>

            {feedback ? (
              <div className={`feedback-card ${currentMeta.accentClass}`}>
                <div className="feedback-header">
                  <span className="feedback-icon">{currentMeta.icon}</span>
                  <span>{currentMeta.label}</span>
                </div>
                <p>{currentMeta.message}</p>
                {feedback.result.judgement !== "CORRECT" ? (
                  <p className="feedback-answer">
                    정답 대사: <strong>{currentQuestion.answer}</strong>
                  </p>
                ) : null}
              </div>
            ) : null}

            <div className="screen-spacer" />

            <button
              className="primary-button primary-button-full"
              onClick={feedback ? handleNext : () => void handleSubmit()}
              disabled={
                submitting || (!feedback && !answer.trim()) || totalQuestions === 0
              }
            >
              {submitting
                ? "채점 중..."
                : feedback
                  ? currentIndex === totalQuestions - 1
                    ? "결과 보러 가기"
                    : "다음 문제"
                  : "정답 확인"}
            </button>
          </section>
        ) : null}

        {screen === "result" ? (
          <section className="screen screen-result">
            <div className="top-bar top-bar-title">
              <button className="icon-button" onClick={handleGoHome}>
                ←
              </button>
              <h2>결과</h2>
            </div>

            <div className="score-card">
              <p className="score-caption">나의 결과</p>
              <p className="score-value">
                {correctCount}
                <span> / {totalQuestions}</span>
              </p>
              <div className="score-breakdown">
                <div>
                  <strong>{correctCount}</strong>
                  <span>정답</span>
                </div>
                <div>
                  <strong>{closeCount}</strong>
                  <span>아깝</span>
                </div>
                <div>
                  <strong>{wrongCount}</strong>
                  <span>오답</span>
                </div>
              </div>
              <p className="score-note">
                ONF 명장면을 다시 떠올려주셔서 고마워요. 아래 카드에서 장면별
                복습도 바로 이어갈 수 있어요.
              </p>
            </div>

            <div className="review-list">
              {questions.map((question, index) => {
                const record = records[index];
                const meta = getJudgementMeta(record?.result.judgement);

                return (
                  <article className="review-card" key={question.id}>
                    <div className="review-head">
                      <span className="review-source">
                        Q{index + 1} · {question.contentTitle}
                      </span>
                      <span className={`review-badge ${meta.accentClass}`}>
                        {meta.shortLabel}
                      </span>
                    </div>

                    <div className="review-copy">
                      <p className="review-given">
                        내 답변: {record?.given?.trim() || "미응답"}
                      </p>
                      <p className="review-answer">정답: {question.answer}</p>
                      <p className="review-similarity">
                        유사도: {record ? `${record.result.similarity}%` : "-"}
                      </p>
                    </div>

                    <a
                      className="review-thumb"
                      href={`${question.youtubeUrl}&t=${question.timestamp}s`}
                      target="_blank"
                      rel="noreferrer"
                    >
                      <img src={question.imageUrl} alt={question.prompt} />
                      <span className="review-thumb-label">
                        {formatTimestamp(question.timestamp)}부터 다시 보기
                      </span>
                    </a>
                  </article>
                );
              })}
            </div>

            <div className="result-actions">
              <button
                className="primary-button primary-button-full"
                onClick={() => setScreen("share")}
              >
                공유 이미지 만들기
              </button>
              <button className="secondary-button" onClick={handleRetry}>
                다시 풀기
              </button>
            </div>
          </section>
        ) : null}

        {screen === "share" ? (
          <section className="screen screen-share">
            <div className="top-bar top-bar-title">
              <button className="icon-button" onClick={() => setScreen("result")}>
                ←
              </button>
              <h2>공유 이미지</h2>
            </div>

            <div className="variant-row">
              {SHARE_VARIANTS.map((variant) => (
                <button
                  key={variant}
                  className={
                    variant === shareVariant
                      ? "variant-button is-active"
                      : "variant-button"
                  }
                  onClick={() => setShareVariant(variant)}
                >
                  {variant}
                </button>
              ))}
            </div>

            <div className={shareCardClass}>
              <div className="share-card-layer share-card-layer-top" />
              <div className="share-pill">ONF QUIZ</div>
              <div className="share-card-content">
                <p>오늘의 ONF 대사 퀴즈 결과</p>
                <strong>
                  {correctCount}
                  <span>/{totalQuestions}</span>
                </strong>
                <small>명장면 대사를 얼마나 기억하고 있는지 확인했어요.</small>
              </div>
              <div className="share-stats">
                <div>
                  <strong>{correctCount}</strong>
                  <span>정답</span>
                </div>
                <div>
                  <strong>{closeCount}</strong>
                  <span>아깝</span>
                </div>
                <div>
                  <strong>{wrongCount}</strong>
                  <span>오답</span>
                </div>
              </div>
            </div>

            <div className="result-actions">
              <button className="primary-button primary-button-full" onClick={handleShare}>
                공유하기
              </button>
              <button className="secondary-button secondary-button-plain" onClick={handleGoHome}>
                홈으로
              </button>
            </div>

            {shareMessage ? <p className="share-message">{shareMessage}</p> : null}
          </section>
        ) : null}

        {error ? <p className="error-banner">{error}</p> : null}
      </div>
    </div>
  );
}

export default App;
