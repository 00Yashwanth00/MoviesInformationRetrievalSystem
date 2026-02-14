package invertedIndex;



import edu.stanford.nlp.pipeline.StanfordCoreNLP;

import java.util.List;
import java.util.Map;
import java.util.Properties;

public class NLP {
    ;

    public static Map<String, Node> buildNlpInvertedIndex() {
        Map<String, Map<Integer, List<Integer>>> indexTable = IndexPersistence.load("/home/yashwanth-r/SixthSem/AIR/Exercises/src/indexes/nlp.idx");
        return NodeLinkedList.buildSkipList(indexTable);
    }

    public static void main(String[] args) {
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize,pos,lemma");
        new StanfordCoreNLP(props);
        System.out.println("CoreNLP loaded successfully");
    }
}
