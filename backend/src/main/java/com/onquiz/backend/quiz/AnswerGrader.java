package com.onquiz.backend.quiz;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class AnswerGrader {

    private static final Pattern TRAILING_REACTIONS =
            Pattern.compile("[\\u314B\\u314E\\u3160\\u315C]+$");
    private static final Pattern SPACES = Pattern.compile("\\s+");
    private static final Pattern NON_TEXT = Pattern.compile("[^\\p{IsAlphabetic}\\p{IsDigit}\\p{IsHangul}]");

    public GradeResponse grade(String answer, String expectedAnswer) {
        String normalizedAnswer = normalize(answer);
        String normalizedExpected = normalize(expectedAnswer);
        int similarity = calculateSimilarity(normalizedAnswer, normalizedExpected);
        Judgement judgement = resolveJudgement(similarity);
        int score = switch (judgement) {
            case CORRECT -> 10;
            case CLOSE -> 5;
            case WRONG -> 0;
        };

        return new GradeResponse(
                normalizedAnswer,
                normalizedExpected,
                similarity,
                judgement,
                score,
                expectedAnswer
        );
    }

    String normalize(String text) {
        String normalized = Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFC)
                .toLowerCase(Locale.ROOT)
                .trim();
        normalized = TRAILING_REACTIONS.matcher(normalized).replaceAll("");
        normalized = NON_TEXT.matcher(normalized).replaceAll("");
        normalized = SPACES.matcher(normalized).replaceAll("");
        return normalized;
    }

    int calculateSimilarity(String left, String right) {
        if (left.isBlank() && right.isBlank()) {
            return 100;
        }

        int maxLength = Math.max(left.length(), right.length());

        if (maxLength == 0) {
            return 100;
        }

        int distance = levenshtein(left, right);
        double ratio = 1.0 - ((double) distance / maxLength);
        return (int) Math.round(ratio * 100);
    }

    private Judgement resolveJudgement(int similarity) {
        if (similarity >= 95) {
            return Judgement.CORRECT;
        }
        if (similarity >= 80) {
            return Judgement.CLOSE;
        }
        return Judgement.WRONG;
    }

    private int levenshtein(String left, String right) {
        int[][] dp = new int[left.length() + 1][right.length() + 1];

        for (int i = 0; i <= left.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= right.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= left.length(); i++) {
            for (int j = 1; j <= right.length(); j++) {
                int cost = left.charAt(i - 1) == right.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + cost
                );
            }
        }

        return dp[left.length()][right.length()];
    }
}
