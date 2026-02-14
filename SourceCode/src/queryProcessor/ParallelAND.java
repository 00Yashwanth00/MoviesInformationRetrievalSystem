package queryProcessor;

import invertedIndex.Node;
import invertedIndex.NodeLinkedList;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelAND {

    private static final ExecutorService pool = Executors.newWorkStealingPool();

    public static List<Integer> intersect(List<Node> postingLists) throws ExecutionException, InterruptedException {

        if(postingLists == null || postingLists.isEmpty()) return List.of();

        Queue<Node> queue = new LinkedList<>(postingLists);

        while(queue.size() > 1) {
            List<Future<Node>> futures = new ArrayList<>();

            while(queue.size() >= 2) {
                Node a  = queue.poll();
                Node b = queue.poll();

                futures.add(pool.submit(() -> NodeLinkedList.intersectSkipLists(a, b)));
            }

            for (Future<Node> f : futures) {
                queue.add(f.get());
            }
        }

        return NodeLinkedList.toList(queue.poll());
    }
}
