package ru.mirea.ivanovrr.fragmentapp;

/** Пункт списка дел и его статус. */
public class Todo {

    private final String title;
    private boolean done;

    public Todo(String title, boolean done) {
        this.title = title;
        this.done = done;
    }

    public String getTitle() {
        return title;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}
