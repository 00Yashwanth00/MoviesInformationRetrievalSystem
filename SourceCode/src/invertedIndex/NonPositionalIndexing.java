package invertedIndex;

import java.util.List;
import java.util.Map;

public class NonPositionalIndexing {
;

    public static Map<String, List<Integer>> buildIndexTable() {
        TextProcessor processor = new BasicTextProcessor();
        return IndexPersistence.load("/home/yashwanth-r/SixthSem/AIR/Exercises/src/indexes/nonpos.idx");
    }
}
