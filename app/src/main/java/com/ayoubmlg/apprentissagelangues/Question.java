package com.ayoubmlg.apprentissagelangues;

public class Question {
    public final String enonce;
    public final String[] choix;
    public final int bonneReponse;
    public final String explication;

    public Question(String enonce, String[] choix, int bonneReponse, String explication) {
        this.enonce = enonce;
        this.choix = choix;
        this.bonneReponse = bonneReponse;
        this.explication = explication;
    }
}
