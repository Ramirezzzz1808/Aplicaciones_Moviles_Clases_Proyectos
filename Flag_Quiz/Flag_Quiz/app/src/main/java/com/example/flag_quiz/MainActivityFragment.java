package com.example.flag_quiz;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewAnimationUtils;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.io.IOException;
import java.io.InputStream;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import android.widget.LinearLayout;
public class MainActivityFragment extends Fragment {
    private static final String TAG = "FlagQuizActivity";
    private static final int FLAGS_IN_QUIZ = 10;

    private List<String> fileNameList = new ArrayList<>();
    private List<String> quizCountriesList = new ArrayList<>();
    private Set<String> regionsSet;
    private String correctAnswer;
    private int totalGuesses;
    private int correctGuesses;
    private int guessRows;
    private SecureRandom random = new SecureRandom();
    private Handler handler = new Handler();
    private Animation shakeAnimation;

    private LinearLayout mainLayout;
    private TextView questionNumberTextView;
    private ImageView flagImageView;
    private TableLayout buttonTableLayout;
    private TextView answerTextView;
    private TableRow[] guessTableRows = new TableRow[4];

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        View view = inflater.inflate(R.layout.fragment_main, container, false);

        questionNumberTextView = view.findViewById(R.id.questionNumberTextView);
        flagImageView = view.findViewById(R.id.flagImageView);
        buttonTableLayout = view.findViewById(R.id.buttonTableLayout);
        answerTextView = view.findViewById(R.id.answerTextView);

        guessTableRows[0] = (TableRow) buttonTableLayout.getChildAt(0);
        guessTableRows[1] = (TableRow) buttonTableLayout.getChildAt(1);
        guessTableRows[2] = (TableRow) buttonTableLayout.getChildAt(2);
        guessTableRows[3] = (TableRow) buttonTableLayout.getChildAt(3);

        for (TableRow row : guessTableRows) {
            for (int column = 0; column < row.getChildCount(); column++) {
                Button button = (Button) row.getChildAt(column);
                button.setOnClickListener(guessButtonListener);
            }
        }

        shakeAnimation = AnimationUtils.loadAnimation(getActivity(), R.anim.shake);
        shakeAnimation.setRepeatCount(3);

        return view;
    }

    public void updateGuessRows(SharedPreferences sharedPreferences) {
        String choices = sharedPreferences.getString("pref_numberOfChoices", "4");
        guessRows = Integer.parseInt(choices) / 2;

        for (TableRow row : guessTableRows) {
            row.setVisibility(View.GONE);
        }

        for (int row = 0; row < guessRows; row++) {
            guessTableRows[row].setVisibility(View.VISIBLE);
        }
    }

    public void updateRegions(SharedPreferences sharedPreferences) {
        regionsSet = sharedPreferences.getStringSet("pref_regionsToInclude", null);
    }

    public void resetQuiz() {
        AssetManager assets = getActivity().getAssets();
        fileNameList.clear();

        try {
            if (regionsSet != null) {
                for (String region : regionsSet) {
                    String[] paths = assets.list(region);
                    for (String path : paths) {
                        fileNameList.add(path.replace(".png", ""));
                    }
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Error cargando imágenes de assets", e);
        }

        correctGuesses = 0;
        totalGuesses = 0;
        quizCountriesList.clear();

        int flagCounter = 1;
        int numberOfFlags = fileNameList.size();

        while (flagCounter <= FLAGS_IN_QUIZ && numberOfFlags > 0) {
            int randomIndex = random.nextInt(numberOfFlags);
            String filename = fileNameList.get(randomIndex);

            if (!quizCountriesList.contains(filename)) {
                quizCountriesList.add(filename);
                flagCounter++;
            }
        }

        loadNextFlag();
    }

    private void loadNextFlag() {
        String nextImage = quizCountriesList.remove(0);
        correctAnswer = nextImage;
        answerTextView.setText("");

        questionNumberTextView.setText(getString(R.string.question, (correctGuesses + 1), FLAGS_IN_QUIZ));

        String region = nextImage.substring(0, nextImage.indexOf('-'));
        AssetManager assets = getActivity().getAssets();

        try (InputStream stream = assets.open(region + "/" + nextImage + ".png")) {
            Drawable flag = Drawable.createFromStream(stream, nextImage);
            flagImageView.setImageDrawable(flag);
        } catch (IOException e) {
            Log.e(TAG, "Error cargando " + nextImage, e);
        }

        Collections.shuffle(fileNameList);

        int correctIndex = fileNameList.indexOf(correctAnswer);
        fileNameList.add(fileNameList.remove(correctIndex));

        for (int row = 0; row < guessRows; row++) {
            for (int column = 0; column < guessTableRows[row].getChildCount(); column++) {
                Button newGuessButton = (Button) guessTableRows[row].getChildAt(column);
                newGuessButton.setEnabled(true);

                String filename = fileNameList.get((row * 2) + column);
                newGuessButton.setText(getCountryName(filename));
            }
        }

        int row = random.nextInt(guessRows);
        int column = random.nextInt(2);
        TableRow randomRow = guessTableRows[row];
        String countryName = getCountryName(correctAnswer);
        ((Button) randomRow.getChildAt(column)).setText(countryName);
    }

    private String getCountryName(String name) {
        return name.substring(name.indexOf('-') + 1).replace('_', ' ');
    }

    private View.OnClickListener guessButtonListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            Button guessButton = ((Button) v);
            String guess = guessButton.getText().toString();
            String answer = getCountryName(correctAnswer);
            totalGuesses++;

            if (guess.equals(answer)) {
                correctGuesses++;
                answerTextView.setText(answer + "!");
                answerTextView.setTextColor(getResources().getColor(android.R.color.holo_green_dark, getContext().getTheme()));

                disableButtons();

                if (correctGuesses == FLAGS_IN_QUIZ) {
                    double percentCorrect = (correctGuesses / (double) totalGuesses) * 100.0;

                    // Crear diálogo mediante Builder
                    androidx.appcompat.app.AlertDialog.Builder builder =
                            new androidx.appcompat.app.AlertDialog.Builder(getActivity());

                    // Usar formato simple concatenado para evitar fallos del formateador de Android
                    String message = totalGuesses + " guesses, " + String.format("%.2f", percentCorrect) + "% correct";

                    builder.setMessage(message);
                    builder.setPositiveButton(R.string.reset_quiz, new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface dialog, int which) {
                            resetQuiz();
                        }
                    });
                    builder.setCancelable(false);

                    androidx.appcompat.app.AlertDialog quizResults = builder.create();
                    quizResults.show();
                } else {
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            loadNextFlag();
                        }
                    }, 2000);
                }
            } else {
                flagImageView.startAnimation(shakeAnimation);
                answerTextView.setText(R.string.incorrect_answer);
                answerTextView.setTextColor(getResources().getColor(android.R.color.holo_red_dark, getContext().getTheme()));
                guessButton.setEnabled(false);
            }
        }
    };

    private void disableButtons() {
        for (int row = 0; row < guessRows; row++) {
            TableRow tableRow = guessTableRows[row];
            for (int i = 0; i < tableRow.getChildCount(); i++) {
                tableRow.getChildAt(i).setEnabled(false);
            }
        }
    }
}