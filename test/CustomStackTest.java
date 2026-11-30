package test;

import structures.CustomStack;
import org.junit.jupiter.api.Test;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class CustomStackTest {

    @Test
    public void testEmptyStack() {
        CustomStack<String> stack = new CustomStack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    public void testPush() {
        CustomStack<String> stack = new CustomStack<>();

        stack.push("A");
        stack.push("B");

        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
        assertEquals("B", stack.peek());
    }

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

    @Test
    public void testPeek() {
        CustomStack<String> stack = new CustomStack<>();

        stack.push("A");
        stack.push("B");

        assertEquals("B", stack.peek());
        assertEquals("B", stack.peek());
        assertEquals(2, stack.size());
    }

    @Test
    public void testEmptyPop() {
        CustomStack<String> stack = new CustomStack<>();

        assertThrows(NoSuchElementException.class, () -> stack.pop());
    }

    @Test
    public void testEmptyPeek() {
        CustomStack<String> stack = new CustomStack<>();

        assertThrows(NoSuchElementException.class, () -> stack.peek());
    }

    @Test
    public void testGenericStack() {
        CustomStack<Integer> stack = new CustomStack<>();

        stack.push(10);
        stack.push(20);

        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());
    }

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

@Test
public void testContainsEmptyStack() {
    CustomStack<String> stack = new CustomStack<>();

    assertFalse(stack.contains("Fourth Wing"));
}

@Test
public void testContainsDoesNotModifyStack() {
    CustomStack<String> stack = new CustomStack<>();

    stack.push("Fourth Wing");
    stack.push("Powerless");

    assertTrue(stack.contains("Fourth Wing"));
    assertEquals(2, stack.size());
    assertEquals("Powerless", stack.peek());
}

@Test
public void testContainsAfterPop() {
    CustomStack<String> stack = new CustomStack<>();

    stack.push("Fourth Wing");
    stack.pop();

    assertFalse(stack.contains("Fourth Wing"));
}
}