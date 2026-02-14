package invertedIndex;



import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class InvertedIndex {

    private static final Map<Integer, String> idToMovie = new HashMap<>();
    private static int MOVIE_ID = 1;

    Map<String, Map<Integer, List<Integer>>> buildPositionalInvertedIndexTable(TextProcessor processor)
    {

        Map<String, Map<Integer, List<Integer>>> invertedIndex = new HashMap<>();

        try {
            List<String> lines = Files.readAllLines(
                    Path.of("./src/invertedIndex/movies.txt"),
                    StandardCharsets.ISO_8859_1
            );

            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\t", 2);
                if (parts.length < 2) continue;

                String movieName = parts[0].trim();
                String description = parts[1].trim();

                idToMovie.put(MOVIE_ID, movieName);

                List<String> tokens = processor.process(description);

                for (int pos = 0; pos < tokens.size(); pos++) {
                    String word = tokens.get(pos);
                    if (word.isBlank()) continue;

                    invertedIndex
                            .computeIfAbsent(word, k -> new HashMap<>())
                            .computeIfAbsent(MOVIE_ID, k -> new ArrayList<>());

                    invertedIndex.get(word).get(MOVIE_ID).add(pos);

                }

                MOVIE_ID++;
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

//        IndexPersistence.save(idToMovie, "/home/yashwanth-r/SixthSem/AIR/Exercises/src/indexes/movies.idx");

        MOVIE_ID = 1;
        return invertedIndex;
    }


    Map<String, List<Integer>> buildInvertedIndexTable(TextProcessor processor) {
        Map<String, List<Integer>> invertedIndex = new HashMap<>();
        try {
            List<String> lines = Files.readAllLines(
                    Path.of("./src/invertedIndex/movies.txt"),
                    StandardCharsets.ISO_8859_1
            );

            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\t", 2);
                if (parts.length < 2) continue;

                String movieName = parts[0].trim();
                String description = parts[1].trim();

                idToMovie.put(MOVIE_ID, movieName);

                List<String> tokens = processor.process(description);

                for (String word : tokens) {
                    if (word.isBlank()) continue;

                    invertedIndex.computeIfAbsent(word, k -> new ArrayList<>());
                    invertedIndex.get(word).add(MOVIE_ID);
                }

                MOVIE_ID++;
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        MOVIE_ID = 1;

        return invertedIndex;
    }

    public static Map<Integer, String> getIdToMovie() {
        return IndexPersistence.load("/home/yashwanth-r/SixthSem/AIR/Exercises/src/indexes/movies.idx");
    }

}
