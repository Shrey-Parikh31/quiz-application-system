package quizapp.model;

public interface IQuestion {
    String getText();
    String[] getOptions();
    String getCorrectAnswer();
    int getMarks();
}