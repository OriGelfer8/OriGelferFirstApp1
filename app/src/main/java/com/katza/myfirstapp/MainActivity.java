package com.katza.myfirstapp;

import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import nl.dionsegijn.konfetti.xml.KonfettiView;
import nl.dionsegijn.konfetti.core.Party;
import nl.dionsegijn.konfetti.core.PartyFactory;
import nl.dionsegijn.konfetti.core.emitter.Emitter;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    EditText guessInput;
    EditText min,max;
    int minNum,maxNum;
    Button checkButton;
    Button newGameButton;

    TextView feedback;
    TextView attempts;

    int randomNumber;
    int counter;
    boolean gameOver;

    KonfettiView konfettiView;
    Button btnPlus10;

    Button btnMinus10;
    ImageView ivTrophy;

    final int MAX_ATTEMPTS = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        guessInput = findViewById(R.id.guessInput);
        min = findViewById(R.id.min);
        max = findViewById(R.id.max);

        checkButton = findViewById(R.id.checkButton);
        checkButton.setOnClickListener(this);

        newGameButton = findViewById(R.id.newGameButton);
        newGameButton.setOnClickListener(this);

        feedback = findViewById(R.id.feedback);
        attempts = findViewById(R.id.attempts);

        konfettiView = findViewById(R.id.konfettiView);
        konfettiView.setVisibility(View.GONE);

        btnPlus10 = findViewById(R.id.btnPlus10);
        btnPlus10.setOnClickListener(this);

        btnMinus10 = findViewById(R.id.btnMinus10);
        btnMinus10.setOnClickListener(this);

        ivTrophy = findViewById(R.id.ivTrophy);
        ivTrophy.setVisibility(View.GONE);

        startNewGame();
    }

    private void setListeners() {
        //
    }

    private void initViews() {
        //
    }

    @Override
    public void onClick(View v) {

        int viewId = v.getId();

        if (viewId == R.id.checkButton) {

            if (gameOver)
                return;

            String guessText = guessInput.getText().toString().trim();

            if (guessText.isEmpty()) {
                Toast.makeText(this, "נא להכניס מספר", Toast.LENGTH_SHORT).show();
                return;
            }

            int guess;

            try {
                guess = Integer.parseInt(guessText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "נא להכניס מספר תקין", Toast.LENGTH_SHORT).show();
                return;
            }

            if (guess < minNum || guess > maxNum) {
                Toast.makeText(this, "הכנס מספר בין " + minNum + " ל-" + maxNum, Toast.LENGTH_SHORT).show();
                return;
            }

            counter++;

            int distance = Math.abs(guess - randomNumber);

            attempts.setText("מספר ניסיונות: " + counter);

            if (guess > randomNumber) {

                feedback.setText("המספר גדול מדי! " + getTemperature(distance));
                feedback.setTextColor(Color.RED);

            } else if (guess < randomNumber) {

                feedback.setText("המספר קטן מדי! " + getTemperature(distance));
                feedback.setTextColor(Color.RED);

            } else {

                feedback.setText("כל הכבוד! גילית את המספר הנכון ב-" + counter + " ניסיונות");
                feedback.setTextColor(Color.GREEN);

                ivTrophy.setVisibility(View.VISIBLE);
                gameOver = true;

                // יצירת קונפטי
                Party party = new PartyFactory(
                        new Emitter(100L, TimeUnit.MILLISECONDS).max(100)
                )
                        .angle(270)
                        .setSpeedBetween(0f, 30f)
                        .setDamping(0.9f)
                        .position(0.5, 0.3)
                        .timeToLive(2000L)
                        .build();

                konfettiView.setVisibility(View.VISIBLE);
                konfettiView.start(party);

                konfettiView.postDelayed(() -> {
                    konfettiView.setVisibility(View.GONE);
                }, 2500);
            }

            // בדיקה אם נגמרו הניסיונות
            if (!gameOver && counter == MAX_ATTEMPTS) {

                feedback.setText("הפסדת! המספר שהוגרל היה " + randomNumber);
                feedback.setTextColor(Color.RED);
                gameOver = true;
            }

            // השבתת הכפתורים בסיום המשחק
            if (gameOver) {

                checkButton.setEnabled(false);
                btnPlus10.setEnabled(false);
                btnMinus10.setEnabled(false);
            }
        }

        else if (viewId == R.id.btnPlus10) {

            String text = guessInput.getText().toString().trim();

            if (text.isEmpty())
                return;

            int currentGuess;

            try {
                currentGuess = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                return;
            }

            if (currentGuess + 10 <= maxNum) {
                guessInput.setText(String.valueOf(currentGuess + 10));
            }
        }

        else if (viewId == R.id.btnMinus10) {

            String text = guessInput.getText().toString().trim();

            if (text.isEmpty())
                return;

            int currentGuess;

            try {
                currentGuess = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                return;
            }

            if (currentGuess - 10 >= minNum) {
                guessInput.setText(String.valueOf(currentGuess - 10));
            }
        }

        else if (viewId == R.id.newGameButton) {

            startNewGame();
        }
    }

    // התחלת משחק חדש ואיפוס כל הנתונים
    public void startNewGame() {

        String minText = min.getText().toString().trim();
        String maxText = max.getText().toString().trim();

        if (minText.isEmpty() || maxText.isEmpty()) {
            Toast.makeText(this, "נא להכניס מינימום ומקסימום", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            minNum = Integer.parseInt(minText);
            maxNum = Integer.parseInt(maxText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "נא להכניס מספרים תקינים", Toast.LENGTH_SHORT).show();
            return;
        }

        if (minNum >= maxNum) {
            Toast.makeText(this, "המקסימום חייב להיות גדול מהמינימום", Toast.LENGTH_SHORT).show();
            return;
        }

        Random random = new Random();
        randomNumber = random.nextInt(maxNum - minNum + 1) + minNum;

        counter = 0;
        gameOver = false;

        guessInput.setText(String.valueOf((maxNum + minNum) / 2));

        feedback.setText("");
        feedback.setTextColor(Color.BLACK);

        attempts.setText("מספר ניסיונות: 0");

        ivTrophy.setVisibility(View.GONE);
        konfettiView.setVisibility(View.GONE);

        checkButton.setEnabled(true);
        btnPlus10.setEnabled(true);
        btnMinus10.setEnabled(true);

        min.setEnabled(false);
        max.setEnabled(false);
    }

    // חישוב רמת הקרבה למספר
    public String getTemperature(int distance) {

        if (distance >= 1 && distance <= 5) {
            return "🔥 רותח";
        }

        else if (distance >= 6 && distance <= 10) {
            return "☀️ חם";
        }

        else if (distance >= 11 && distance <= 20) {
            return "💧 קר";
        }

        else {
            return "❄️ קפוא";
        }
    }
}