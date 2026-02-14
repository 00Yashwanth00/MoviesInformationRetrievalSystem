package invertedIndex;

import java.util.Map;

public class VocabularyIndex {

    Map<String, Node> skipIndex;
    private final BPlusTree tree;

     public VocabularyIndex() {
        InvertedIndex invertedIndex = new InvertedIndex();
        skipIndex = NodeLinkedList.buildSkipList(invertedIndex.buildPositionalInvertedIndexTable(new BasicTextProcessor()));
        tree = new BPlusTree(4);
     }

     public BPlusTree buildVocabularyIndex() {
         for (Map.Entry<String, Node> entry : skipIndex.entrySet()) {
             tree.insert(entry.getKey(), entry.getValue());
         }
         return tree;
     }

}
