package infrastructure.repositories;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * OOAD Principle: DRY (Don't Repeat Yourself).
 * A Generic Abstract Base Class to handle common File I/O operations.
 * @param <T> The Entity type (e.g., Customer, Vehicle)
 * @param <ID> The type of the Entity's ID (usually String)
 */
public abstract class AbstractFileRepository<T, ID> {

    protected final String filePath;
    protected final String DELIMITER = ";";

    public AbstractFileRepository(String filePath) {
        this.filePath = filePath;
        ensureFileExists();
    }

    // --- ABSTRACT METHODS (Subclasses MUST implement these) ---

    protected abstract T mapToEntity(String line);
    protected abstract String mapToText(T entity);
    protected abstract ID getIdOf(T entity);

    // --- GENERIC IMPLEMENTATIONS ---

    public List<T> findAll() {
        List<T> entities = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                entities.add(mapToEntity(line.strip()));
            }
        } catch (IOException e) {
            System.err.println("Error reading file " + filePath + ": " + e.getMessage());
        }
        return entities;
    }

    public T findById(ID id) {
        return findAll().stream()
                .filter(e -> getIdOf(e).equals(id))
                .findFirst()
                .orElse(null);
    }

    public boolean save(T entity) {
        List<T> allEntities = findAll();
        boolean found = false;

        for (int i = 0; i < allEntities.size(); i++) {
            if (getIdOf(allEntities.get(i)).equals(getIdOf(entity))) {
                allEntities.set(i, entity); // Update existing
                found = true;
                break;
            }
        }

        if (!found) {
            allEntities.add(entity); // Add new
        }

        return writeAllToFile(allEntities);
    }

    protected boolean writeAllToFile(List<T> entities) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
            for (T e : entities) {
                writer.write(mapToText(e));
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error writing to file " + filePath + ": " + e.getMessage());
            return false;
        }
    }

    private void ensureFileExists() {
        try {
            File file = new File(filePath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) parentDir.mkdirs();
            if (!file.exists()) file.createNewFile();
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize database file: " + filePath);
        }
    }
}