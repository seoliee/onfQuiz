import type { EvaluationResult, QuizQuestion } from "./types";

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL?.trim() || "http://localhost:8080";

export async function fetchQuestions(): Promise<QuizQuestion[]> {
  const response = await fetch(`${API_BASE_URL}/api/quiz/questions`);

  if (!response.ok) {
    throw new Error("문제를 불러오지 못했습니다.");
  }

  return response.json();
}

export async function evaluateAnswer(payload: {
  answer: string;
  expectedAnswer: string;
}): Promise<EvaluationResult> {
  const response = await fetch(`${API_BASE_URL}/api/quiz/grade`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(payload)
  });

  if (!response.ok) {
    throw new Error("답안을 채점하지 못했습니다.");
  }

  return response.json();
}

