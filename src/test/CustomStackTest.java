package test;

import structures.CustomStack;
import org.junit.jupiter.api.Test;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/** Tests stack operations and item lookup. */
public class CustomStackTest {
    /** Creates a test instance for stack ordering, snapshots, and empty operations. */
    public CustomStackTest() {
    }


    /** Tests null-safe value equality without changing the stack. */
    @Test
    public void testContainsNullAndEqualValues() {
        CustomStack<String> stack = new CustomStack<>();
        stack.push(null);
        stack.push(new String("Title"));

        assertTrue(stack.contains(null));
        assertTrue(stack.contains(new String("Title")));
        assertEquals(2, stack.size());
        assertEquals("Title", stack.pop());
        assertNull(stack.pop());
        assertFalse(stack.contains(null));
    }

    /** Tests empty stack. */
    @Test
    public void testEmptyStack() {
        CustomStack<String> stack = new CustomStack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    /** Tests push. */
    @Test
    public void testPush() {
        CustomStack<String> stack = new CustomStack<>();

        stack.push("A");
        stack.push("B");

        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
        assertEquals("B", stack.peek());
    }

    /** Tests last-in, first-out removal. */
    @Test
    public void testPopLIFO() {
        CustomStack<String> stack = new CustomStack<>();

        stack.push("A");
        stack.push("B");
        stack.push("C");

        assertEquals("C", stack.pop());
        assertEquals("B", stack.pop());
        assertEquals("A", stack.pop());

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    /** Tests peek. */
    @Test
    public void testPeek() {
        CustomStack<String> stack = new CustomStack<>();

        stack.push("A");
        stack.push("B");

        assertEquals("B", stack.peek());
        assertEquals("B", stack.peek());
        assertEquals(2, stack.size());
    }

    /** Tests empty pop. */
    @Test
    public void testEmptyPop() {
        CustomStack<String> stack = new CustomStack<>();

        assertThrows(NoSuchElementException.class, () -> stack.pop());
    }

    /** Tests empty peek. */
    @Test
    public void testEmptyPeek() {
        CustomStack<String> stack = new CustomStack<>();

        assertThrows(NoSuchElementException.class, () -> stack.peek());
    }

    /** Tests generic stack. */
    @Test
    public void testGenericStack() {
        CustomStack<Integer> stack = new CustomStack<>();

        stack.push(10);
        stack.push(20);

        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());
    }

    /** Tests item lookup. */
    @Test
    public void testContains() {
        CustomStack<String> stack = new CustomStack<>();

        stack.push("Fourth Wing");
        stack.push("Powerless");
        stack.push("Binding 13");

        assertTrue(stack.contains("Fourth Wing"));
        assertTrue(stack.contains("Powerless"));
        assertTrue(stack.contains("Binding 13"));
        assertFalse(stack.contains("Twilight"));
    }

    /** Tests contains empty stack. */
    @Test
    public void testContainsEmptyStack() {
        CustomStack<String> stack = new CustomStack<>();

        assertFalse(stack.contains("Fourth Wing"));
    }

    /** Tests contains does not modify stack. */
    @Test
    public void testContainsDoesNotModifyStack() {
        CustomStack<String> stack = new CustomStack<>();

        stack.push("Fourth Wing");
        stack.push("Powerless");

        assertTrue(stack.contains("Fourth Wing"));
        assertEquals(2, stack.size());
        assertEquals("Powerless", stack.peek());
    }

    /** Tests contains after pop. */
    @Test
    public void testContainsAfterPop() {
        CustomStack<String> stack = new CustomStack<>();

        stack.push("Fourth Wing");
        stack.pop();

        assertFalse(stack.contains("Fourth Wing"));
    }

    /** Copies top-to-bottom order, including null, without exposing the stack's nodes. */
    @Test
    public void testSnapshotOrderAndIndependence() {
        CustomStack<String> stack = new CustomStack<>();
        assertTrue(stack.toList().isEmpty());
        stack.push("Bottom");
        stack.push(null);
        stack.push("Top");
        java.util.List<String> copy = stack.toList();
        assertEquals(java.util.Arrays.asList("Top", null, "Bottom"), copy);
        copy.clear();
        assertEquals(3, stack.size());
        assertEquals("Top", stack.pop());
        assertNull(stack.pop());
        assertEquals("Bottom", stack.pop());
    }
}
