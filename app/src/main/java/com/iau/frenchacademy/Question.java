package com.iau.frenchacademy;

/** A multiple-choice quiz question. */
public class Question {
    public int id;
    public int categoryId;
    public String text;
    public String[] options = new String[4];
    public String correctAnswer;
}
