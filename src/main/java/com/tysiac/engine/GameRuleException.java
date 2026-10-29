package com.tysiac.engine;

//Próba wykonania ruchu niezgodnego z zasadami albo w złej fazie gry
public class GameRuleException extends RuntimeException {

    public GameRuleException(String message) {
        super(message);
    }
}
