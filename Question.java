package com.coverdash.autoquiz.model;

import java.util.List;

public class Question {
    private final String id;
    private final String questionText;
    private final List<String> answers;

    public Question(String id, String questionText, List<String> answers) {
        this.id = id;
        this.questionText = questionText;
        this.answers = answers;
    }

    public String getId() { return id; }
    public String getQuestionText() { return questionText; }
    public List<String> getAnswers() { return answers; }

    public boolean isCorrect(String attempt, boolean caseSensitive) {
        for (String ans : answers) {
            if (caseSensitive ? ans.trim().equals(attempt.trim()) : ans.trim().equalsIgnoreCase(attempt.trim())) {
                return true;
            }
        }
        return false;
    }
}