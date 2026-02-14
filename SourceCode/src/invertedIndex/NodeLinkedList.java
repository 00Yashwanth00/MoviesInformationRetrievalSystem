package invertedIndex;


import java.util.*;

public class NodeLinkedList {


    public static Map<String, Node> buildSkipList(Map<String, Map<Integer, List<Integer>>> indexTable) {

        Map<String, Node> skipIndex = new HashMap<>();

        for (Map.Entry<String, Map<Integer, List<Integer>>> entry : indexTable.entrySet()) {

            String term = entry.getKey();
            Map<Integer, List<Integer>> postingsMap = entry.getValue();

            // Sort docIDs
            List<Integer> docIDs = new ArrayList<>(postingsMap.keySet());
            Collections.sort(docIDs);

            int n = docIDs.size();
            int skipInterval = (int) Math.sqrt(n);

            Node head = null, prev = null;
            List<Node> nodes = new ArrayList<>();

            // Build posting list
            for (int docID : docIDs) {
                List<Integer> positions = postingsMap.get(docID);

                Node node = new Node(docID, positions);
                nodes.add(node);

                if (head == null) head = node;
                else prev.next = node;

                prev = node;
            }

            // Add skip pointers
            if (skipInterval > 1) {
                for (int i = 0; i + skipInterval < nodes.size(); i += skipInterval) {
                    nodes.get(i).skip = nodes.get(i + skipInterval);
                }
            }

            skipIndex.put(term, head);
        }

        return skipIndex;
    }


    public static Map<String, Node> buildNoSkipList(Map<String, Map<Integer, List<Integer>>> indexTable) {
        Map<String, Node> skipIndex = new HashMap<>();

        for (Map.Entry<String, Map<Integer, List<Integer>>> entry : indexTable.entrySet()) {

            String term = entry.getKey();
            Map<Integer, List<Integer>> postingsMap = entry.getValue();

            // Sort docIDs
            List<Integer> docIDs = new ArrayList<>(postingsMap.keySet());
            Collections.sort(docIDs);

            int n = docIDs.size();
            int skipInterval = (int) Math.sqrt(n);

            Node head = null, prev = null;
            List<Node> nodes = new ArrayList<>();

            // Build posting list
            for (int docID : docIDs) {
                List<Integer> positions = postingsMap.get(docID);

                Node node = new Node(docID, positions);
                nodes.add(node);

                if (head == null) head = node;
                else prev.next = node;

                prev = node;
            }

            skipIndex.put(term, head);
        }

        return skipIndex;
    }

    public static Node intersectSkipLists(Node a, Node b) {

        Node dummy = new Node(-1);
        Node tail = dummy;

        while (a != null && b != null) {

            if (a.docID == b.docID) {
                tail.next = new Node(a.docID);
                tail = tail.next;
                a = a.next;
                b = b.next;
            }
            else if (a.docID < b.docID) {

                if (a.skip != null && a.skip.docID <= b.docID)
                    a = a.skip;
                else
                    a = a.next;
            }
            else {
                if (b.skip != null && b.skip.docID <= a.docID)
                    b = b.skip;
                else
                    b = b.next;
            }
        }

        return dummy.next;
    }

    public static List<Integer> toList(Node head) {
        List<Integer> result = new ArrayList<>();
        while (head != null) {
            result.add(head.docID);
            head = head.next;
        }
        return result;
    }



}



