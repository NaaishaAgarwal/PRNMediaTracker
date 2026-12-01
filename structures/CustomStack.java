package structures;
import java.util.Objects;
import java.util.NoSuchElementException;

/**
 * Stores items in last-in, first-out order.
 * @param <T> the item type
 */
public class CustomStack<T> {

    /**
     * Stores an item and the next node.
     * @param <T> the item type
     */
    private static class Node<T> {
        private T data;
        private Node<T> next;

        /**
         * Creates a node.
         * @param data the item
         * @param next the next node
         */
        private Node(T data, Node<T> next) {
            this.data = data;
            this.next = next;
        }
    }

    private Node<T> top;
    private int size;

    /** Creates an empty stack. */
    public CustomStack() {
        this.top = null;
        this.size = 0;
    }

    /**
     * Pushes an item onto the stack.
     * @param item the item to push
     */
    public void push(T item) {
        top = new Node<>(item, top);
        size++;
    }

    /**
     * Removes and returns the top item from the stack.
     * @return the top item
     * @throws NoSuchElementException if the stack is empty
     */
    public T pop() {
        if (isEmpty()) {
            throw new NoSuchElementException("Stack is empty");
        }
        T item = top.data;
        top = top.next;
        size--;

        return item;
    }

    /**
     * Returns the top item from the stack without removing it.
     * @return the top item
     * @throws NoSuchElementException if the stack is empty
     */
    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Stack is empty");
        }
        return top.data;
    }

    /**
     * Checks if the stack is empty.
     * @return true if the stack is empty, false otherwise
     */
    public boolean isEmpty() {
        return top == null;
    }

    /**
     * Returns the number of items in the stack.
     * @return the number of items in the stack
     */
    public int size() {
        return size;
    }

    /**
     * Checks if the stack contains a specific item.
     * @param item the item to search for
     * @return true if the stack contains the item, false otherwise
     */
    public boolean contains(T item) {
        Node<T> current = top;

        while (current != null) {
            if (Objects.equals(current.data, item)) {
                return true;
            }

            current = current.next;
        }

        return false;
    }
}
