package invertedIndex;

import java.util.List;
import java.util.Map;

public class PositionalIndexing {

    static InvertedIndex invertedIndex = new InvertedIndex();

    public static Map<String, Node> buildIndexTableWithSkipList() {
        TextProcessor processor = new BasicTextProcessor();
        Map<String, Map<Integer, List<Integer>>> indexTable = IndexPersistence.load("/home/yashwanth-r/SixthSem/AIR/Exercises/src/indexes/positional.idx");
        return NodeLinkedList.buildSkipList(indexTable);
    }

    public  static Map<String,Node> buildIndexTableWithNoSkipList() {
        TextProcessor processor = new BasicTextProcessor();
        Map<String, Map<Integer, List<Integer>>> indexTable = invertedIndex.buildPositionalInvertedIndexTable(processor);
        return NodeLinkedList.buildNoSkipList(indexTable);
    }

    public static void main(String[] args) {
        Map<String, Node> indexTable = buildIndexTableWithSkipList();
        for(var s : indexTable.entrySet()) {
            System.out.println(s.getKey() + ": ");
            Node temp = s.getValue();
            while (temp != null) {
                System.out.println(temp.docID + ": " + temp.positions);
                temp = temp.next;
            }
        }
    }
}


