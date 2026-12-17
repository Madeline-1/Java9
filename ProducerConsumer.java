public class ProducerConsumer {
    static class RingBuffer {
        static class Node {
            String value;
            Node next;
        }
        private Node head, tail;
        RingBuffer(int capacity) {
            head = new Node();
            Node current = head;
            for (int i = 0; i < capacity; i++) {
                current.next = new Node();
                current = current.next;
            }
            current.next = head;
            tail = head;
        }
        synchronized void put(String value) throws InterruptedException {
            while (tail.next == head) wait();
            tail.value = value;
            tail = tail.next;
            notifyAll();
        }
        synchronized String take() throws InterruptedException {
            while (head == tail) wait();
            String value = head.value;
            head.value = null;
            head = head.next;
            notifyAll();
            return value;
        }
    }
    static void runDaemon(Runnable action) {
        Thread thread = new Thread(action);
        thread.setDaemon(true);
        thread.start();
    }
    static void produce(int id, RingBuffer first) {
        try {
            for (int n = 1; ; n++) {
                first.put("Потік № " + id
                        + " згенерував повідомлення " + n);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    static void translate(int id, RingBuffer first, RingBuffer second) {
        try {
            while (true) {
                String message = first.take();
                second.put("Потік № " + id
                        + " переклав повідомлення " + message);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    public static void main(String[] args) throws InterruptedException {
        RingBuffer first = new RingBuffer(10);
        RingBuffer second = new RingBuffer(10);
        for (int i = 1; i <= 5; i++) {
            int id = i;
            runDaemon(() -> produce(id, first));
        }
        for (int i = 6; i <= 7; i++) {
            int id = i;
            runDaemon(() -> translate(id, first, second));
        }
        for (int i = 1; i <= 100; i++)
            System.out.println(second.take());
    }
}
