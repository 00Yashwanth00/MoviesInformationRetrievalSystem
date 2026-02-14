package invertedIndex;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class IndexPersistence {

    public static void save(Object index, String filePath) {
        if(!Files.exists(Path.of(filePath))) {
            try {
                Files.createFile(Path.of(filePath));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        try(ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(filePath)))) {
            out.writeObject(index);
            System.out.println("Saved: " + filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save index", e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T load(String filePath) {
        try(ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(filePath)))) {
            return (T) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load index", e);
        }
    }

}
