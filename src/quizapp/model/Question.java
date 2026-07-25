package quizapp.model;

import java.util.Arrays;

public class Question implements IQuestion {
    private String text;
    private String[] options;
    private String correctAnswer;
    private int marks;

    public Question(String text, String[] options, String correctAnswer, int marks) {
        this.text = text;
        this.options = options;
        this.correctAnswer = correctAnswer;
        this.marks = marks;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public String[] getOptions() {
        return options;
    }

    @Override
    public String getCorrectAnswer() {
        return correctAnswer;
    }

    @Override
    public int getMarks() {
        return marks;
    }

    @Override
    public String toString() {
        return "Question{" +
                "text='" + text + '\'' +
                ", options=" + Arrays.toString(options) +
                ", correctAnswer='" + correctAnswer + '\'' +
                ", marks=" + marks +
                '}';
    }
}
