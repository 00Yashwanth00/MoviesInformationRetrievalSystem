package invertedIndex;

import java.util.ArrayList;
import java.util.List;

public class Node {
    int docID;
    List<Integer> positions;   // null if non-positional
    Node next;
    Node skip;

    Node(int docID, List<Integer> positions) {
        this.docID = docID;
        this.positions = positions; // may be null or empty
    }

    Node(int docID) {
        this(docID, new ArrayList<>());
    }

    public int getDocID() {
        return docID;
    }

    public List<Integer> getPositions() {
        return positions;
    }

    public Node getNext() {
        return next;
    }

    public Node getSkip() {
        return skip;
    }
}
