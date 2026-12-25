package com.lulski.aries.agentic.boardgamebuddy;

public class AnswerNotRelevantException extends RuntimeException {

    private final String question;
    private final String answer;

    public AnswerNotRelevantException(String question, String answer) {
        super("Answer not relevant to question: " + question);
        this.question = question;
        this.answer = answer;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }
}
