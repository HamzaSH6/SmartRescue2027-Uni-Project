package repository;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/*  */
public abstract class Repository<T> {
    private final String filePath;
    protected final List<T> items = new ArrayList<>();

    protected Repository(String filePath) {
        this.filePath = filePath;
    }

    /* The unique ID of an object, used by findById() and save() */
    protected abstract String getId(T item);

    /* The first line of the CSV file */
    protected abstract String header();

    /* Builds one object from the fields of one CSV row */
    protected abstract T fromCsv(String[] fields);

    /* Turns one object into the fields of one CSV row */
    protected abstract String[] toCsv(T item);

}
