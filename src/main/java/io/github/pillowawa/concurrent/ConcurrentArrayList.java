package io.github.pillowawa.concurrent;

import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static java.util.Objects.*;

/**
 * A Thread-Safe ArrayList, based on package {@link java.util.concurrent}.
 *
 * @param <E> the type of the element.
 * @author pillow_awa
 */
// 我实现了readObject & writeObject，然后又警告我“可外部化类实现readObject和writeObject"
    // 我不实现吧，又说影响安全性
    // ???
    // WOW, 30 Warnings & 2 Spelling Error(English Words Spelling)
public class ConcurrentArrayList<E> extends AbstractList<E> implements List<E>, Iterable<E> , Externalizable
{
    // Static and Unmodifiable Field
    private static final int DEFAULT_CAPACITY = 16;
    private static final int MAX_ARY_CAPACITY = 33554432; // 2^25
    private static final int OBJ_NOT_FOUND = -1;
    private static final long serialVersionUID = 1L;
    // Final Fields
    private final ReentrantReadWriteLock modifying = new ReentrantReadWriteLock();
    private final ReentrantReadWriteLock.WriteLock write = modifying.writeLock();
    private final ReentrantReadWriteLock.ReadLock read = modifying.readLock();
    // Variable Fields
    private volatile AtomicReferenceArray<Object> fetch;
    private volatile int currentCapacity;
    private volatile int size = 0;

    /**
     * Parameterized Constructor.
     * @param initialCapacity range of usable capacity: [1, 33554432]
     */
    public ConcurrentArrayList(int initialCapacity) /* Parameterized Constructor */ {
        if (initialCapacity <= 0) throw new IllegalArgumentException("Range of Capacity: [1, 33554432]");
        if (initialCapacity > MAX_ARY_CAPACITY) throw new IllegalArgumentException("Range of Capacity: [1, 33554432]");
        fetch = new AtomicReferenceArray<>(initialCapacity);
        this.currentCapacity = initialCapacity;
    }

    /**
     * Default Constructor with default capacity(16)
     */
    public ConcurrentArrayList() /* Default Constructor Declaration */ {
        this(DEFAULT_CAPACITY);
    }

    public ConcurrentArrayList(Collection<? extends E> collection) {
        requireNonNull(collection);
        fetch = new AtomicReferenceArray<>(collection.toArray());
        size = collection.size();
        this.currentCapacity = fetch.length();
    }

    public ConcurrentArrayList(E[] elements) {
        this();
        requireNonNull(elements);
        for (E e : elements) {
            add(e);
        }
    }

    // Operations of List
    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        int current = size();
        checkIndex(index, current);
        return (E) fetch.get(index);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean add(E e) {
        requireNonNull(e);
        write.lock();
        try {
            if (size() == fetch.length()) {
                increaseCapacity();
            }
            fetch.set(size(), e);
            size += 1;
            return true;
        } finally {
            write.unlock();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        requireNonNull(element);
        write.lock();
        try {
            int current = size();
            checkIndex(index, current);
            Object e = fetch.get(index);
            fetch.set(index, element);
            return (E) e;
        } finally {
            write.unlock();
        }
    }

    @Override
    public void add(int index, E element) {
        requireNonNull(element);
        write.lock();
        try {
            checkIndex(index, size() + 1);
            if (size() == fetch.length()) increaseCapacity();
            for (int i = size(); i > index; i--) {
                fetch.set(i, fetch.get(i - 1));
            }
            fetch.set(index, element);
            size += 1;
        } finally {
            write.unlock();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        write.lock();
        try {
            checkIndex(index, size());
            Object e = fetch.get(index);
            for (int i = index; i < size() - 1; i++) {
                fetch.set(i, fetch.get(i + 1));
            }
            fetch.set(size() - 1, null);
            size -= 1;
            return (E) e;
        } finally {
            write.unlock();
        }
    }

    @Override
    public int indexOf(Object o) {
        int current = size();
        for (int i = 0; i < current; i++) {
            if (Objects.equals(o, fetch.get(i))) {
                return i;
            }
        }
        return OBJ_NOT_FOUND;
    }

    @Override
    public int lastIndexOf(Object o) {
        int current = size() - 1;
        for (int i = current; i >= 0 ; i--) {
            if (Objects.equals(o, fetch.get(i))) return i;
        }
        return OBJ_NOT_FOUND;
    }

    @Override
    public void clear() {
        write.lock();
        try {
            fetch = new AtomicReferenceArray<>(currentCapacity);
            size = 0;
        } finally {
            write.unlock();
        }
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        requireNonNull(c);
        if (c == this) c = new ArrayList<>(c);
        write.lock();
        try {
            checkIndex(index, size() + 1);
            int size__ = c.size();
            if ((long) size__ + (long) size() > MAX_ARY_CAPACITY)
                throw new IllegalStateException("Unexpected Situation: The Size has been out of range[1, 33554432]");
            ensureCapacity(size() + size__);
            for (int i = size() - 1; i >= index; i--) {
                fetch.set(i + size__, fetch.get(i));
            }
            int i = index;
            for (E e : c) {
                fetch.set(i++, requireNonNull(e));
            }
            size += size__; // ???
        } finally {
            write.unlock();
        }
        return true;
    }

    @Override

    public Iterator<E> iterator() {
        return new Itr();
    }

    @Override
    public ListIterator<E> listIterator() {
        return new ListItr();
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        checkIndex(index, size());
        return new ListItr(index);
    }

    /**
     * @param fromIndex low endpoint (inclusive) of the subList
     * @param toIndex   high endpoint (exclusive) of the subList
     * @return <b>A different List, is not itself!</b>
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<E> subList(int fromIndex, int toIndex) {
        read.lock();
        try {
            checkFromToIndex(fromIndex, toIndex, size());
            if (toIndex == fromIndex)
                return new ConcurrentArrayList<>();
            ConcurrentArrayList<E> sub = new ConcurrentArrayList<>(toIndex - fromIndex);
            for (int i = fromIndex; i < toIndex; i++) {
                sub.add((E) fetch.get(i));
            }
            return sub;
        } finally {
            read.unlock();
        }
    }

    @Override
    protected void removeRange(int fromIndex, int toIndex) {
        if (fromIndex == toIndex) return;
        write.lock();
        try {
            checkFromToIndex(fromIndex, toIndex, size());
            int movement = size() - toIndex;
            if (movement > 0) {
                for (int i = 0; i < movement; i++) {
                    fetch.set(fromIndex + i, fetch.get(toIndex + i));
                }
            }
            for (int i = size() - (toIndex - fromIndex); i < size(); i++) {
                fetch.set(i, null);
            }
            size -= (toIndex - fromIndex); // ???
        } finally {
            write.unlock();
        }
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) != OBJ_NOT_FOUND;
    }

    @Override
    public boolean remove(Object o) {
        requireNonNull(o);
        write.lock();
        try {
            for (int i = 0; i < size(); i++) {
                if (Objects.equals(o, fetch.get(i))) {
                    remove(i);
                    return true;
                }
            }
            return false;
        } finally {
            write.unlock();
        }
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        requireNonNull(c);
        if (c == this) return true;
        read.lock();
        try {
            for (Object o : c) { // O(n^2) implementation
                if (!contains(o)) return false;
            }
            return true;
        } finally {
            read.unlock();
        }
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        requireNonNull(c);
        if (c == this) c = new ArrayList<>(c);
        write.lock();
        try {
            if ((long) size() + (long) c.size() > MAX_ARY_CAPACITY) {
                throw new IllegalStateException("Unexpected Situation: The Size Num has been out of range[1, 33554432]!");
            }
            ensureCapacity(size() + c.size());
            for (E e : c) {
                add(e);
            }
            return true;
        } finally {
            write.unlock();
        }
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        requireNonNull(c);
        if (c == this) {
            boolean r = size() > 0;
            clear();
            return r;
        }
        write.lock();
        try {
            return retain(c, false, 0, size());
        } finally {
            write.unlock();
        }
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        requireNonNull(c);
        if (c == this) {
            return false;
        }
        write.lock();
        try {
            return retain(c, true, 0, size());
        } finally {
            write.unlock();
        }
    }


    private boolean retain(Collection<?> c, boolean complement, int from, int to) {
        requireNonNull(c);
        int q;
        for (q = from; ; q++) {
            if (q == to) return false;
            if (c.contains(fetch.get(q)) != complement) {
                break;
            }
        }
        @SuppressWarnings("unused") int p = q++;
        for (int r = q; r < to; r++) {
            Object o;
            if (c.contains(o = fetch.get(r)) == complement) {
                fetch.set(p++, o);
            }
        }
        for (int i = p; i < to; i++) {
            fetch.set(i, null);
        }
        size -= to - p; // ???
        return true;
    }

    @Override
    public String toString() {
        read.lock();
        try {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(fetch.get(i));
            }
            sb.append("]");
            return sb.toString();
        } finally {
            read.unlock();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void replaceAll(UnaryOperator<E> operator) {
        requireNonNull(operator);
        write.lock();
        try {
            for (int i = 0; i < size(); i++) {
                fetch.set(i, requireNonNull(operator.apply((E) fetch.get(i))));
            }
        } finally {
            write.unlock();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void sort(Comparator<? super E> c) {
        requireNonNull(c);
        write.lock();
        try {
            Object[] arr = new Object[size()];
            for (int i = 0; i < size(); i++) {
                arr[i] = fetch.get(i);
            }
            Arrays.sort(arr, (Comparator<? super Object>) c);
            for (int i = 0; i < size(); i++) {
                fetch.set(i, arr[i]);
            }
        } finally {
            write.unlock();
        }
    }

    @Override
    public Spliterator<E> spliterator() {
        return new ListSpr();
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean removeIf(Predicate<? super E> filter) {
        requireNonNull(filter);
        write.lock();
        try {
            int fast = 0;
            int slow = 0;
            int currentSize = size();
            while (fast < currentSize) {
                Object e = fetch.get(fast);
                if (!filter.test((E) e)) {
                    if (fast != slow) {
                        fetch.set(slow, e);
                    }
                    slow++;
                }
                fast++;
            }
            for (int i = slow; i < currentSize; i++) {
                fetch.set(i, null);
            }
            size = slow;
            return fast != slow;
        } finally {
            write.unlock();
        }
    }

    @Override
    public Stream<E> stream() {
        return StreamSupport.stream(spliterator(), false);
    }

    @Override
    public Stream<E> parallelStream() {
        return StreamSupport.stream(spliterator(), true);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void forEach(Consumer<? super E> action) {
        requireNonNull(action);
        read.lock();
        AtomicReferenceArray<Object> local;
        int s1;
        try {
            local = fetch;
            s1 = size;
        } finally {
            read.unlock();
        }
//        assert local != null;
        for (int i = 0; i < s1; i++) {
            action.accept((E) local.get(i));
        }
    }

    @Override
    public Object[] toArray() {
        read.lock();
        try {
            Object[] o = new Object[size];
            for (int i = 0; i < size; i++) {
                o[i] = fetch.get(i);
            }
            return o;
        } finally {
            read.unlock();
        }
    }

    // clone
    public List<?> copy() {
        return new ConcurrentArrayList<>(toArray());
    }

    private void increaseCapacity() {
        int next = currentCapacity;
        next = next + (next >> 1) + 1;
        if (next > MAX_ARY_CAPACITY || next <= 0) throw new IllegalStateException("Range:[1, 33554432]");
        AtomicReferenceArray<Object> copy = new AtomicReferenceArray<>(next);
        for (int i = 0; i < size(); i++) {
            copy.set(i, fetch.get(i));
        }
        fetch = copy;
        currentCapacity = next;
    }

    private void ensureCapacity(int minCapa) {
        int cap = currentCapacity;
        if (minCapa <= cap) return;
        while (cap < minCapa) {
            cap = (cap + (cap >> 1) + 1);
            if (cap > MAX_ARY_CAPACITY || cap <= 0) throw new IllegalStateException("Capacity out of Range:[1, 33554432]");
        }
        AtomicReferenceArray<Object> copy = new AtomicReferenceArray<>(cap);
        this.currentCapacity = cap;
        for (int i = 0; i < size(); i++) {
            copy.set(i, fetch.get(i));
        }
        fetch = copy;
    }

    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        read.lock();
        try {
            // --- elements ---
            Object[] elements = new Object[size()];
            for (int i = 0; i < size(); i++) {
                elements[i] = fetch.get(i);
            }
            out.writeObject(elements);
            // --- Capacity ---
            out.writeInt(currentCapacity);
            // --- size ---
            out.writeInt(size);
        } finally {
            read.unlock();
        }
    }

    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        write.lock();
        try {
            Object[] elements = (Object[]) in.readObject();
            int capacity = in.readInt();
            int size = in.readInt();
            this.currentCapacity = Math.max(capacity, size);
            this.fetch = new AtomicReferenceArray<>(this.currentCapacity);
            for (int i = 0; i < size; i++) {
                fetch.set(i, elements[i]);
            }
            this.size = size;
        } finally {
            write.unlock();
        }
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        throw new NotSerializableException("io.github.pillowawa.concurrent.ConcurrentArrayList");
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        throw new NotSerializableException("io.github.pillowawa.concurrent.ConcurrentArrayList");
    }

    private final class Itr implements Iterator<E> {
        final AtomicReferenceArray<Object> snapshot;
        final int currentSize;
        int pointer = 0;

        {
            read.lock();
            try {
                snapshot = new AtomicReferenceArray<>(toArray());
                currentSize = size();
            } finally {
                read.unlock();
            }
        }

        @Override
        public boolean hasNext() {
            return pointer < currentSize;
        }

        @Override
        @SuppressWarnings("unchecked")
        public E next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            E e = (E) snapshot.get(pointer);
            pointer++;
            return e;
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException("Read-Only Iterator");
        }

        @Override
        public void forEachRemaining(Consumer<? super E> action) {
            requireNonNull(action);
            while(hasNext()) {
                action.accept(next());
            }
        }
    }

    private final class ListSpr implements Spliterator<E> {
        final AtomicReferenceArray<Object> snapshot;
        final int currentSize;
        int pointer;

        public ListSpr() {
            read.lock();
            try {
                snapshot = new AtomicReferenceArray<>(toArray());
                currentSize = size();
                pointer = 0;
            } finally {
                read.unlock();
            }
        }
        ///  Range:[pointer, size), a.k.a. [3rd arg, 2nd arg)
        public ListSpr(AtomicReferenceArray<Object> snapshot, int size, int pointer) {
            this.snapshot = snapshot;
            currentSize = size;
            this.pointer = pointer;
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean tryAdvance(Consumer<? super E> action) {
            requireNonNull(action);
            if (pointer < currentSize) {
                action.accept((E) snapshot.get(pointer));
                pointer += 1;
                return true;
            }
            return false;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void forEachRemaining(Consumer<? super E> action) {
            requireNonNull(action);
            for (; pointer < currentSize; pointer++)
                action.accept((E) snapshot.get(pointer));
        }

        @Override
        public Spliterator<E> trySplit() {
            int lo = pointer;
            int mid = (lo + currentSize) >>> 1;
            if (lo < mid) {
                pointer = mid;
                return new ListSpr(snapshot, mid, lo);
            }
            return null;
        }

        @Override
        public long estimateSize() {
            return currentSize - pointer;
        }

        @Override
        public long getExactSizeIfKnown() {
            return currentSize - pointer;
        }

        @Override
        public int characteristics() {
            return SIZED | CONCURRENT | ORDERED | NONNULL;
        }
    }

    private final class ListItr implements ListIterator<E> { // To make superclass's equal method not throw Exception
        final AtomicReferenceArray<Object> snapshot ;
        final int current ;
        int pointer = 0;

        {
            read.lock();
            try {
                snapshot = new AtomicReferenceArray<>(toArray());
                current = size();
            } finally {
                read.unlock();
            }
        }

        public ListItr() {}

        public ListItr(int start) {
            this.pointer = start;
        }


        @Override
        public boolean hasNext() {
            return pointer < current;
        }

        @Override
        @SuppressWarnings("unchecked")
        public E next() {
            if (!hasNext()) throw new NoSuchElementException();
            Object o = snapshot.get(pointer);
            pointer++;
            return (E) o;
        }

        @Override
        public boolean hasPrevious() {
            return pointer > 0;
        }

        @Override
        @SuppressWarnings("unchecked")
        public E previous() {
            if (!hasPrevious()) throw new NoSuchElementException();
            return (E) snapshot.get(--pointer);
        }

        @Override
        @SuppressWarnings("unused")
        public int nextIndex() {
            return pointer;
        }

        @Override
        @SuppressWarnings("unused")
        public int previousIndex() {
            return pointer - 1;
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException("Read-Only ListIterator");
        }

        @Override
        public void forEachRemaining(Consumer<? super E> action) {
            requireNonNull(action);
            while (hasNext()) {
                action.accept(next());
            }
        }

        @Override
        public void set(E e) {
            throw new UnsupportedOperationException("Read-Only ListIterator");
        }

        @Override
        public void add(E e) {
            throw new UnsupportedOperationException("Read-Only ListIterator");
        }
    }
}
// I_Died.png