package invertedIndex;



import java.util.Arrays;
import java.util.List;

public class BasicTextProcessor implements TextProcessor {
    @Override
    public List<String> process(String text) {
        return Arrays.asList(
                text.toLowerCase()
                        .replaceAll("[^a-z0-9 ]", "")
                        .split("\\s+")
        );
    }
}
