package com.iau.frenchacademy;

/** A lesson topic, e.g. Greetings or Food. */
public class Category {
    public int id;
    public String name;
    public String description;
    public String icon;
    public int wordCount;
    public boolean completed;
    public int bestScore;   // best quiz percentage (0-100), -1 if no quiz taken
}
