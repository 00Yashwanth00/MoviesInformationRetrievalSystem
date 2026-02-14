package invertedIndex;

import toleranceRetrieval.LevenshteinDistanceRetriever;
import toleranceRetrieval.ToleranceRetriever;

import java.util.*;

public class BPlusTree {


    class SplitResult {
        String promoteKey;
        BPlusNode rightNode;

        SplitResult(String key, BPlusNode node) {
            this.promoteKey = key;
            this.rightNode = node;
        }
    }


    private final int order;
    private BPlusNode root;

    public BPlusTree(int order) {
        this.order = order;
        this.root = new LeafNode();
    }

    /* ================= SEARCH ================= */

    public List<Node> search(String key, int k) {
        BPlusNode curr = root;

        List<Node> results = new ArrayList<>();

        while (!curr.isLeaf) {
            InternalNode internal = (InternalNode) curr;
            int i = 0;
            while (i < internal.keys.size() &&
                    key.compareTo(internal.keys.get(i)) >= 0) {
                i++;
            }
            curr = internal.children.get(i);
        }

        LeafNode leaf = (LeafNode) curr;
        for (int i = 0; i < leaf.keys.size(); i++) {
            if (leaf.keys.get(i).equals(key)) {
                results.add(leaf.postingPointers.get(i));
                return results;
            }
        }

//        System.out.println("WARNING! : Couldn't find the word \"" + key + "\" in dictionary.\n Computing closest key...\n");
        return getSimilarTerms(key, k);
    }

    private List<Node> getSimilarTerms(String key, int k) {
        ToleranceRetriever toleranceRetriever = new LevenshteinDistanceRetriever(getAllTerms());

        List<String> candidates = toleranceRetriever.getCandidates(key, k);

        List<Node> results = new ArrayList<>();

        for(String candidate : candidates) {
            results.addAll(search(candidate, k));
        }

//        System.out.println(results);
        return  results;
    }

    /* ================= INSERT ================= */

    public void insert(String key, Node postingHead) {

        SplitResult result = insertRecursive(root, key, postingHead);

        if (result != null) {
            InternalNode newRoot = new InternalNode();
            newRoot.keys.add(result.promoteKey);
            newRoot.children.add(root);
            newRoot.children.add(result.rightNode);
            root = newRoot;
        }
    }



    private SplitResult insertRecursive(BPlusNode node, String key, Node postingHead) {

        // 1. FIX: Leaf Logic - Delegate directly to insertIntoLeaf
        if (node.isLeaf) {
            return insertIntoLeaf((LeafNode) node, key, postingHead);
        }

        // Internal Node Logic (This part was mostly correct)
        InternalNode internal = (InternalNode) node;
        int i = 0;
        while (i < internal.keys.size() && key.compareTo(internal.keys.get(i)) >= 0) {
            i++;
        }

        SplitResult childSplit = insertRecursive(internal.children.get(i), key, postingHead);

        if (childSplit == null) return null;

        internal.keys.add(i, childSplit.promoteKey);
        internal.children.add(i + 1, childSplit.rightNode);

        if (internal.keys.size() < order) return null;

        return splitInternal(internal);
    }


    private SplitResult insertIntoLeaf(LeafNode leaf, String key, Node postingHead) {
        int i = 0;
        while (i < leaf.keys.size() && key.compareTo(leaf.keys.get(i)) > 0) {
            i++;
        }

        // If key exists, append the new posting to the existing chain
        if (i < leaf.keys.size() && leaf.keys.get(i).equals(key)) {
            Node existingHead = leaf.postingPointers.get(i);

            // Traverse to end of list and append (or add to front)
            // assuming Node has a 'next' pointer
            while(existingHead.next != null) {
                existingHead = existingHead.next;
            }
            existingHead.next = postingHead;

            return null; // No split needed, just updated data
        }

        // Standard Insert Logic
        leaf.keys.add(i, key);
        leaf.postingPointers.add(i, postingHead);

        if (leaf.keys.size() < order) return null;

        return splitLeaf(leaf);
    }


    /* ================= SPLIT ================= */

    private SplitResult splitLeaf(LeafNode leaf) {

        int mid = leaf.keys.size() / 2;
        LeafNode newLeaf = new LeafNode();

        newLeaf.keys.addAll(leaf.keys.subList(mid, leaf.keys.size()));
        newLeaf.postingPointers.addAll(
                leaf.postingPointers.subList(mid, leaf.postingPointers.size()));

        leaf.keys.subList(mid, leaf.keys.size()).clear();
        leaf.postingPointers.subList(mid, leaf.postingPointers.size()).clear();

        newLeaf.next = leaf.next;
        leaf.next = newLeaf;

        // promote FIRST key of new leaf
        return new SplitResult(newLeaf.keys.get(0), newLeaf);
    }


    private SplitResult splitInternal(InternalNode node) {

        int mid = node.keys.size() / 2;
        String promoteKey = node.keys.get(mid);

        InternalNode newNode = new InternalNode();

        newNode.keys.addAll(node.keys.subList(mid + 1, node.keys.size()));
        newNode.children.addAll(
                node.children.subList(mid + 1, node.children.size()));

        node.keys.subList(mid, node.keys.size()).clear();
        node.children.subList(mid + 1, node.children.size()).clear();

        return new SplitResult(promoteKey, newNode);
    }


    public void printLeaves() {
        BPlusNode curr = root;
        while (!curr.isLeaf) {
            curr = ((InternalNode) curr).children.get(0);
        }

        LeafNode leaf = (LeafNode) curr;
        while (leaf != null) {
            System.out.println(leaf.keys);
            System.out.println(leaf.postingPointers);
            leaf = leaf.next;
        }
    }

    public Set<String> getAllTerms() {
        Set<String> terms = new HashSet<>();

        BPlusNode curr = root;
        while (!curr.isLeaf) {
            curr = ((InternalNode) curr).children.get(0);
        }

        LeafNode leaf = (LeafNode) curr;
        while (leaf != null) {
            terms.addAll(leaf.keys);
            leaf = leaf.next;
        }
        return terms;
    }


    public static BPlusTree buildTree(Map<String, Node> indexTable, int order) {
        BPlusTree tree = new BPlusTree(order);
        for(var entry : indexTable.entrySet()) {
            tree.insert(entry.getKey(), entry.getValue());
        }

        System.out.println("Size of dictionary: " + indexTable.size());
        return tree;
    }

}
