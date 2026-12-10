package calculator;

public class ArrayStack<T> implements StackInterface<T> {
    private T[] data;
    private int top;
    private static final int DEFAULT_CAPACITY = 10;

    @SuppressWarnings("unchecked")
    public ArrayStack() {
        data = (T[]) new Object[DEFAULT_CAPACITY];
        top = -1;
    }

    @Override
    public void push(T item) {
        if (top == data.length - 1) {
            resize();
        }
        data[++top] = item;
    }

    @Override
    public T pop() {
        if (isEmpty()) {
            throw new java.util.EmptyStackException();
        }
        T item = data[top];
        data[top] = null;
        top--;
        return item;
    }

    @Override
    public T peek() {
        if (isEmpty()) {
            throw new java.util.EmptyStackException();
        }
        return data[top];
    }

    @Override
    public boolean isEmpty() {
        return top == -1;
    }

    @Override
    public int size() {
        return top + 1;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        T[] newData = (T[]) new Object[data.length * 2];
        for (int i = 0; i <= top; i++) {
            newData[i] = data[i];
        }
        data = newData;
    }
}
