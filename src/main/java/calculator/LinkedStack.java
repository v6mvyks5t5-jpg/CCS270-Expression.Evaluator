package calculator;

public class LinkedStack<E> implements StackInterface<E> {
    private static class Node<E> {
        private final E element;
        private final Node<E> next;

        private Node(E element, Node<E> next) {
            this.element = element;
            this.next = next;
        }
    }

    private Node<E> top;
    private int size;

    @Override
    public void push(E element) {
        top = new Node<>(element, top);
        size++;
    }

    @Override
    public E pop() {
        if (isEmpty()) {
            throw new java.util.EmptyStackException();
        }
        E element = top.element;
        top = top.next;
        size--;
        return element;
    }

    @Override
    public E peek() {
        if (isEmpty()) throw new java.util.EmptyStackException();
        return top.element;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public int size() {
        return size;
    }
}
