package invertedIndex;

import java.util.List;
import java.util.Map;

public class BuildIndexes {

    public static void main(String[] args) {

        InvertedIndex baseBuilder = new InvertedIndex();

        TextProcessor basicProcessor = new BasicTextProcessor();

        Map<String, List<Integer>> nonPos = baseBuilder.buildInvertedIndexTable(basicProcessor);

        IndexPersistence.save(nonPos, "/home/yashwanth-r/SixthSem/AIR/Exercises/src/indexes/nonpos.idx");

        Map<String, Map<Integer, List<Integer>>> positional =
                baseBuilder.buildPositionalInvertedIndexTable(basicProcessor);

        IndexPersistence.save(positional, "/home/yashwanth-r/SixthSem/AIR/Exercises/src/indexes/positional.idx");

        NLP_Processor processor = new NLP_Processor();

        Map<String, Map<Integer, List<Integer>>> nlp =
                baseBuilder.buildPositionalInvertedIndexTable(processor);

        IndexPersistence.save(nlp, "/home/yashwanth-r/SixthSem/AIR/Exercises/src/indexes/nlp.idx");


        System.out.println("All indexes built & saved.");
    }
}
