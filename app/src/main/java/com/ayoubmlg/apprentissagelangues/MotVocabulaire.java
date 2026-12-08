package com.ayoubmlg.apprentissagelangues;

public class MotVocabulaire {
    public final long id;
    public final String mot;
    public final String traduction;

    public MotVocabulaire(long id, String mot, String traduction) {
        this.id = id;
        this.mot = mot;
        this.traduction = traduction;
    }
}
