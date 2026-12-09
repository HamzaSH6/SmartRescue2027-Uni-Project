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

/* Parent class of every repository. It Keeps the objects in a list and reads/writes them to a CSV file,
so this code is written once instead of in every repository. A subclass only says how one object maps to one CSV row.
T is the type of object stored, for instance Emergency or Hospital. */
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

    /* Reads every object from the file. If the file does not exist yet, it is created empty */
    public void load() throws IOException {
        items.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine(); // skips the header line
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    items.add(fromCsv(parseLine(line)));
                } catch (RuntimeException e) {
                    System.err.println("Skipped line " + lineNumber + " of " + filePath + ": " + e.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            saveAll();
        }
    }

    /* Writes every object to the file, replacing its old contents */
    public void saveAll() throws IOException {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println(header());
            for (T item : items) {
                writer.println(toLine(toCsv(item)));
            }
        }
    }

    /* Adds a new object or replaces the stored one with the same ID, then writes the file */
    public void save(T item) throws IOException {
        int index = indexOf(getId(item));
        if (index >= 0) {
            items.set(index, item);
        } else {
            items.add(item);
        }
        saveAll();
    }

    /* Saves the changes made to an object that is already stored */
    public void update(T item) throws IOException {
        save(item);
    }

    /* Returns the object with this ID, or null if none */
    public T findById(String id) {
        int index = indexOf(id);
        return index >= 0 ? items.get(index) : null;
    }

    /* Returns a copy of the list, so callers cannot change the stored list directly */
    public List<T> findAll() {
        return new ArrayList<>(items);
    }

    /* Search used by the subclasses */
    protected List<T> findWhere(Predicate<T> condition) {
        List<T> result = new ArrayList<>();
        for (T item : items) {
            if (condition.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    /* Next ID with this prefix, for instance "ID5" if "ID4" is the highest saved ID, so IDs stay unique after the program restarts. */
    public String nextId(String prefix) {
        int highest = 0;
        for (T item : items) {
            String id = getId(item);
            if (id.startsWith(prefix)) {
                try {
                    highest = Math.max(highest, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException e) {
                    // an ID with a different format: ignore it
                }
            }
        }
        return prefix + String.format("%04d", highest + 1);
    }

    private int indexOf(String id) {
        for (int i = 0; i < items.size(); i++) {
            if (getId(items.get(i)).equals(id)) {
                return i;
            }
        }
        return -1;
    }

    // CSV helpers:-

    /* Joins fields into one line. A field containing a comma or quote is wrapped in quotes */
    private static String toLine(String[] fields) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                line.append(',');
            }
            String field = fields[i] == null ? "" : fields[i].replace("\n", " ");
            if (field.contains(",") || field.contains("\"")) {
                field = "\"" + field.replace("\"", "\"\"") + "\"";
            }
            line.append(field);
        }
        return line.toString();
    }

    /* Splits one line into fields, respecting fields wrapped in quotes */
    private static String[] parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"'); // an escaped quote ""
                    i++;
                } else if (c == '"') {
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }
}
