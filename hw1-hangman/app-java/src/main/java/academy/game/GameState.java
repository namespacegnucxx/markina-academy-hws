package academy.game;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class GameState {
    private final int maximumTries;
    private int usedTries;
    private final String secretWord;
    private final char[] guessedMask;

    private final Set<Character> usedLetters;

    public GameState(int maximumTries, String secretWord) {
        this.maximumTries = maximumTries;
        this.usedLetters = new HashSet<>();
        this.usedTries = 0;
        this.secretWord = secretWord;
        this.guessedMask = new char[secretWord.length()];
        Arrays.fill(this.guessedMask, '*');
    }

    public void update(char userInput) {
        usedLetters.add(userInput);
        boolean goodGuess = false;
        for (int i = 0; i < secretWord.length(); i++) {
            if (secretWord.charAt(i) == userInput) {
                guessedMask[i] = userInput;
                goodGuess = true;
            }
        }
        if (!goodGuess) {
            usedTries++;
        }
    }

    public boolean usedLetter(char userInput) {
        return usedLetters.contains(userInput);
    }

    public boolean haveWon() {
        for (char c : guessedMask) {
            if (c == '*') {
                return false;
            }
        }
        return true;
    }

    public boolean haveLost() {
        return usedTries > maximumTries;
    }

    public int getUsedTries() {
        return usedTries;
    }

    public int getMaximumTries() {
        return maximumTries;
    }

    public String getGuessedMask() {
        return new String(guessedMask);
    }

    public String getSecretWord() {
        return secretWord;
    }
}
