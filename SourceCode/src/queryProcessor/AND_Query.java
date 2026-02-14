package queryProcessor;

import invertedIndex.Node;

import java.util.ArrayList;
import java.util.List;

public class AND_Query {
    public static List<Integer> andNoSkip(List<Integer> p1, List<Integer> p2) {
        List<Integer> result = new ArrayList<>();
        if(p1 == null || p2 == null) return result;
        int i = 0, j = 0;
        int m = p1.size(), n = p2.size();
        while(i < m && j < n) {
            int a = p1.get(i);
            int b = p2.get(j);

            if(a == b) {
                result.add(a);
                i++;
                j++;
            }
            else if(a < b) i++;
            else j++;
        }

        return result;
    }

    public static  List<Integer> andSkip(Node p1, Node p2) {
        List<Integer> result = new ArrayList<>();

        while(p1 != null && p2 != null) {
            int a = p1.getDocID();
            int b = p2.getDocID();
            if(a == b) {
                result.add(a);
                p1 = p1.getNext();
                p2 = p2.getNext();
            } else if(a < b) {
                if(p1.getSkip() != null && p1.getSkip().getDocID() <= b) p1 = p1.getSkip();
                else p1 = p1.getNext();
            } else {
                if(p2.getSkip() != null && p2.getSkip().getDocID() <= a) p2 = p2.getSkip();
                else p2 = p2.getNext();
            }
        }

        return result;
    }
}
