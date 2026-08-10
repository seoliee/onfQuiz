export type QuizQuestion = {
  id: number;
  prompt: string;
  answer: string;
  imageUrl: string;
  clipUrl?: string | null;
  timestamp: number;
  contentTitle: string;
  youtubeUrl: string;
};

export type EvaluationResult = {
  normalizedAnswer: string;
  normalizedExpected: string;
  similarity: number;
  judgement: "CORRECT" | "CLOSE" | "WRONG";
  score: number;
};
