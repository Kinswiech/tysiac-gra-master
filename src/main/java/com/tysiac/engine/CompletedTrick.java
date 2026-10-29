package com.tysiac.engine;

//Zakończona lewa: kto wyszedł, kto odpowiedział, atut w chwili lewy, zwycięzca i punkty
public record CompletedTrick(int leadPlayer, Card leadCard, int responsePlayer, Card responseCard,
                             Suit trump, int winner, int points) {
}
