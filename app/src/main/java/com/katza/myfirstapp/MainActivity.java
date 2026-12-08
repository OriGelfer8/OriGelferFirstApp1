package com.katza.myfirstapp;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import nl.dionsegijn.konfetti.core.Party;
import nl.dionsegijn.konfetti.core.Position;
import nl.dionsegijn.konfetti.core.emitter.Emitter;
import nl.dionsegijn.konfetti.core.PartyFactory;
import java.util.concurrent.TimeUnit;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

import nl.dionsegijn.konfetti.xml.KonfettiView;

public class MainActivity extends AppCompatActivity implements View.OnClickListener{
    EditText guessInput;
    Button checkButton;
    Button newGameButton;

    TextView feedback;
    TextView attempts;

    int randomNumber;
    int counter;
    boolean gameOver;
     KonfettiView konfettiView;//קונפטי-רעיון שלי




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        guessInput = findViewById(R.id.guessInput);

        checkButton = findViewById(R.id.checkButton);
        checkButton.setOnClickListener(this);

        newGameButton = findViewById(R.id.newGameButton);
        newGameButton.setOnClickListener(this);

        feedback = findViewById(R.id.feedback);
        attempts = findViewById(R.id.attempts);

        Random random = new Random();
        randomNumber = random.nextInt(100) + 1;
        counter = 0;
        gameOver = false;
        konfettiView = findViewById(R.id.konfettiView);//קונפטי-רעיון שלי
    }

    @Override
    public void onClick(View v) {

        int viewId = v.getId();
        if (viewId == R.id.checkButton) {
            if (gameOver)
                return;

            String guessText = guessInput.getText().toString();

            if (guessText.isEmpty()) {
                Toast.makeText(this, "נא להכניס מספר", Toast.LENGTH_SHORT).show();
                return;
            }
            int guess = Integer.parseInt(guessText);
            if (guess < 1 || guess > 100) {
                Toast.makeText(this, "הכנס מספר בין 1 ל-100", Toast.LENGTH_SHORT).show();
                return;
            }
            counter++;
            attempts.setText("מספר ניסיונות: " + counter);

            if (guess > randomNumber) {
                feedback.setText("המספר גדול מדי, נסה מספר קטן יותר ");
            }

            else if (guess < randomNumber) {
                feedback.setText("המספר קטן מדי, נסה מספר גדול יותר ");
            }

            else {
                feedback.setText("כל הכבוד! גילית את המספר הנכון ב-"
                        + counter + " ניסיונות");

                gameOver = true;
                checkButton.setEnabled(false);

                Party party = new PartyFactory(//קונפטי-רעיון שלי
                        new Emitter(100L, TimeUnit.MILLISECONDS).max(100)
                )
                        .angle(270)
                        .setSpeedBetween(0f, 30f)
                        .setDamping(0.9f)
                        .position(0.5, 0.3)
                        .timeToLive(2000L)
                        .build();

                konfettiView.start(party);
            }
        }

        else if (viewId == R.id.newGameButton) {

            Random random = new Random();
            randomNumber = random.nextInt(100) + 1;

            counter = 0;
            gameOver = false;

            guessInput.setText("");
            feedback.setText("");
            attempts.setText("מספר ניסיונות: 0");

            checkButton.setEnabled(true);
        }
    }



   }