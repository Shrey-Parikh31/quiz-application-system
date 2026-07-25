package quizapp.util;

import quizapp.model.Question;
import javax.swing.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;

public class QuestionLoader {

    public static ArrayList<Question> loadQuestions(String questionsFile, String answersFile) {
        ArrayList<Question> questions = new ArrayList<>();
        ArrayList<String> correctAnswers = loadAnswers(answersFile);

        try (BufferedReader qReader = new BufferedReader(new FileReader(questionsFile))) {
            String questionLine;
            int index = 0;
            while ((questionLine = qReader.readLine()) != null) {
                String[] parts = questionLine.split(";");
                if (parts.length == 6 && index < correctAnswers.size()) {
                    String text = parts[0];
                    String[] options = Arrays.copyOfRange(parts, 1, 5);
                    String correctAnswer = correctAnswers.get(index).trim();
                    int marks = Integer.parseInt(parts[5].trim());
                    questions.add(new Question(text, options, correctAnswer, marks));
                    index++;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error loading questions: " + e.getMessage());
        }
        return questions;
    }

    private static ArrayList<String> loadAnswers(String answersFile) {
        ArrayList<String> answers = new ArrayList<>();
        try (BufferedReader aReader = new BufferedReader(new FileReader(answersFile))) {
            String answerLine;
            while ((answerLine = aReader.readLine()) != null) {
                answers.add(answerLine.trim());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error loading answers: " + e.getMessage());
        }
        return answers;
    }
}