package invertedIndex;


import java.util.ArrayList;
import java.util.List;

abstract class BPlusNode {
    List<String> keys;
    boolean isLeaf;

    BPlusNode(boolean isLeaf) {
        this.isLeaf = isLeaf;
        this.keys = new ArrayList<>();
    }
}

class InternalNode extends BPlusNode {
    List<BPlusNode> children;

    InternalNode() {
        super(false);
        children = new ArrayList<>();
    }
}

class LeafNode extends BPlusNode {

    List<Node> postingPointers;
    LeafNode next;

    LeafNode() {
        super(true);
        postingPointers = new ArrayList<>();
    }
}
