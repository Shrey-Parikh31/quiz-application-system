package quizapp;

import quizapp.model.Question;
import quizapp.util.QuestionLoader;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class QuizAppGUI extends JFrame {
    private String userName;
    private int maxMarks;
    private ArrayList<Question> questionsList;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private boolean lifelineUsed = false;
    private static final int TIME_LIMIT = 20;
    private int timerCount = TIME_LIMIT;
    private Timer timer;

    private JLabel questionLabel, timerLabel, scoreLabel;
    private JButton[] optionButtons;
    private JButton lifelineButton, submitButton;
    private JTextField nameField, marksField;
    private JPanel mainPanel, loginPanel, quizPanel;

    public QuizAppGUI() {
        setTitle("Quiz Application");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel = new JPanel(new CardLayout());
        add(mainPanel);

        initLoginScreen();
        initQuizScreen();
        mainPanel.add(loginPanel, "Login");
        mainPanel.add(quizPanel, "Quiz");

        showLoginScreen();
    }

    private void initLoginScreen() {
        loginPanel = new JPanel();
        loginPanel.setLayout(new GridLayout(3, 2, 10, 10));

        loginPanel.add(new JLabel("Enter your name:"));
        nameField = new JTextField();
        loginPanel.add(nameField);

        loginPanel.add(new JLabel("Enter maximum marks:"));
        marksField = new JTextField();
        loginPanel.add(marksField);

        JButton startButton = new JButton("Start Quiz");
        startButton.addActionListener(e -> startQuiz());
        loginPanel.add(startButton);
    }

    private void initQuizScreen() {
        quizPanel = new JPanel();
        quizPanel.setLayout(new BorderLayout());

        questionLabel = new JLabel("Question will appear here", SwingConstants.CENTER);
        quizPanel.add(questionLabel, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel(new GridLayout(2, 2));
        optionButtons = new JButton[4];
        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i] = new JButton();
            optionButtons[i].addActionListener(new AnswerButtonListener());
            optionsPanel.add(optionButtons[i]);
        }
        quizPanel.add(optionsPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        lifelineButton = new JButton("Use Lifeline");
        lifelineButton.addActionListener(e -> useLifeline());
        bottomPanel.add(lifelineButton);

        submitButton = new JButton("Submit Quiz");
        submitButton.addActionListener(e -> submitQuiz());
        bottomPanel.add(submitButton);

        timerLabel = new JLabel("Time left: " + TIME_LIMIT);
        scoreLabel = new JLabel("Score: " + score);
        bottomPanel.add(timerLabel);
        bottomPanel.add(scoreLabel);

        quizPanel.add(bottomPanel, BorderLayout.SOUTH);
    }

    private void showLoginScreen() {
        ((CardLayout) mainPanel.getLayout()).show(mainPanel, "Login");
    }

    private void startQuiz() {
        userName = nameField.getText();
        try {
            maxMarks = Integer.parseInt(marksField.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for marks.");
            return;
        }

        questionsList = QuestionLoader.loadQuestions("Questions.txt", "Answers.txt");
        Collections.shuffle(questionsList);

        int currentMarks = 0;
        ArrayList<Question> selectedQuestions = new ArrayList<>();
        for (Question q : questionsList) {
            if (currentMarks + q.getMarks() <= maxMarks) {
                selectedQuestions.add(q);
                currentMarks += q.getMarks();
            }
            if (currentMarks >= maxMarks) {
                break;
            }
        }
        questionsList = selectedQuestions;

        if (questionsList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No questions available for the specified marks.");
            return;
        }

        ((CardLayout) mainPanel.getLayout()).show(mainPanel, "Quiz");
        showNextQuestion();
    }

    private void showNextQuestion() {
        if (currentQuestionIndex >= questionsList.size()) {
            submitQuiz();
            return;
        }

        Question currentQuestion = questionsList.get(currentQuestionIndex);
        questionLabel.setText("<html>Question " + (currentQuestionIndex + 1) + ": " + currentQuestion.getText() + "</html>");

        for (int i = 0; i < currentQuestion.getOptions().length; i++) {
            optionButtons[i].setText(currentQuestion.getOptions()[i]);
            optionButtons[i].setEnabled(true);
        }

        startTimer();
    }

    private class AnswerButtonListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            stopTimer();
            JButton clickedButton = (JButton) e.getSource();
            String selectedAnswer = clickedButton.getText();
            processAnswer(selectedAnswer);
        }
    }

    private void processAnswer(String selectedAnswer) {
        Question currentQuestion = questionsList.get(currentQuestionIndex);
        if (selectedAnswer.equals(currentQuestion.getCorrectAnswer())) {
            score += currentQuestion.getMarks();
            scoreLabel.setText("Score: " + score);
            JOptionPane.showMessageDialog(this, "Correct! You've earned " + currentQuestion.getMarks() + " points.");
        } else {
            JOptionPane.showMessageDialog(this, "Incorrect. No points awarded.");
        }
        currentQuestionIndex++;
        showNextQuestion();
    }

    private void useLifeline() {
        if (lifelineUsed) {
            JOptionPane.showMessageDialog(this, "You have already used your lifeline.");
            return;
        }
        lifelineUsed = true;

        Question currentQuestion = questionsList.get(currentQuestionIndex);
        List<String> options = new ArrayList<>(List.of(currentQuestion.getOptions()));
        options.removeIf(option -> option.equals(currentQuestion.getCorrectAnswer()));
        Collections.shuffle(options);

        for (int i = 0; i < 2; i++) {
            for (JButton button : optionButtons) {
                if (button.getText().equals(options.get(i))) {
                    button.setEnabled(false);
                }
            }
        }
    }

    private void submitQuiz() {
        stopTimer();
        JOptionPane.showMessageDialog(this, "Quiz completed! Your score: " + score);
        System.exit(0);
    }

    private void startTimer() {
        timerCount = TIME_LIMIT;
        timerLabel.setText("Time left: " + timerCount);
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                timerLabel.setText("Time left: " + timerCount + " seconds");
                timerCount--;

                if (timerCount < 0) {
                    timer.cancel();
                    JOptionPane.showMessageDialog(QuizAppGUI.this, "Time's up! Moving to the next question.");
                    currentQuestionIndex++;
                    showNextQuestion();
                }
            }
        }, 0, 1000);
    }

    private void stopTimer() {
        if (timer != null) {
            timer.cancel();
        }
    }
}