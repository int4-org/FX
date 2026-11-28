package org.int4.fx.values.domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import javafx.util.Subscription;

import org.int4.common.collection.Immutable;
import org.int4.common.collection.cow.BTreeList;
import org.int4.fx.values.domain.Edit.IndexedChange;

/**
 * A domain of values backed by an ordered, immutable list.
 * <p>
 * A list domain is editable: {@link #editor()} returns an editor through which
 * items can be added, removed or replaced. Each edit produces a new domain and
 * publishes the change as a transition.
 *
 * @param <T> the value type
 */
public final class ListDomain<T> implements Domain<T> {
  private static final Membership.Excluded MISSING_EXCLUSION = new Membership.Excluded(DomainTemplates.MISSING);
  private static final View<?> NOOP_VIEW = new View<>() {};

  /**
   * Creates a list domain from the supplied items.
   *
   * @param <T> the value type
   * @param items the items, cannot be {@code null} but can be empty
   * @return a new list domain, never {@code null}
   * @throws NullPointerException if {@code items} is {@code null}
   */
  @SafeVarargs
  public static <T> ListDomain<T> of(T... items) {
    return from(Arrays.asList(items));
  }

  /**
   * Creates a list domain backed by the supplied list. The list is copied, so
   * later modifications to the supplied list do not affect the returned domain.
   *
   * @param <T> the value type
   * @param items the items, cannot be {@code null} but can be empty
   * @return a new list domain, never {@code null}
   * @throws NullPointerException if {@code items} is {@code null}
   */
  public static <T> ListDomain<T> from(List<? extends T> items) {
    return new ListDomain<>(toBTreeList(Objects.requireNonNull(items, "items")), false);
  }

  /**
   * Creates a frozen {@link BTreeList} with the supplied items, reusing the
   * structure of a {@link BTreeList} when possible.
   *
   * @param <T> the value type
   * @param items the items, cannot be {@code null}
   * @return a frozen list, never {@code null}
   */
  static <T> BTreeList<T> toBTreeList(Collection<? extends T> items) {
    if(items instanceof BTreeList<?> list) {
      @SuppressWarnings("unchecked")
      BTreeList<T> cast = (BTreeList<T>)list;

      return cast.snapshot();
    }

    BTreeList<T> result = new BTreeList<>(items);

    result.freeze();

    return result;
  }

  /**
   * Creates a stable snapshot of the supplied elements.
   * <p>
   * The snapshot reuses the supplied list when it is already immutable, and
   * otherwise copies it. A non-list collection is copied into an unmodifiable
   * list.
   *
   * @param <T> the value type
   * @param elements the elements, cannot be {@code null}
   * @return a stable list, never {@code null}
   */
  static <T> List<T> snapshot(Collection<? extends T> elements) {
    if(elements instanceof List<?> list) {
      @SuppressWarnings("unchecked")
      List<T> cast = (List<T>)list;

      return Immutable.of(cast);
    }

    return Collections.unmodifiableList(new ArrayList<>(elements));
  }

  /**
   * The items in this domain. This list is frozen, so it can be shared with
   * views and other domains without copying; a modification requires a fork
   * or snapshot first.
   */
  private final BTreeList<T> items;

  private final boolean includesNull;
  private final Membership.Excluded notContained;

  private volatile IndexedView<T> indexedView;

  private ListDomain(BTreeList<T> items, boolean includesNull) {
    items.freeze();

    this.items = items;
    this.includesNull = includesNull;
    this.notContained = new Membership.Excluded(DomainTemplates.notContained(items));
  }

  @Override
  public boolean contains(T value) {
    return evaluate(value).isMember();
  }

  @Override
  public Membership evaluate(T value) {
    if(value == null) {
      return includesNull ? Membership.MEMBER : MISSING_EXCLUSION;
    }

    return items.contains(value) ? Membership.MEMBER : notContained;
  }

  @Override
  public ListDomain<T> nullable() {
    return new ListDomain<>(items, true);
  }

  @Override
  public View<T> view(Class<?>... classes) {
    for(Class<?> cls : classes) {
      if(View.class.isAssignableFrom(cls) && cls.isAssignableFrom(IndexedView.class)) {
        return indexedView();
      }
    }

    @SuppressWarnings("unchecked")
    View<T> noop = (View<T>)NOOP_VIEW;

    return noop;
  }

  @Override
  public <V extends View<T>> V requireView(Class<?> viewClass) {
    View<T> view = view(viewClass);

    if(viewClass.isInstance(view)) {
      @SuppressWarnings("unchecked")
      V cast = (V)viewClass.cast(view);

      return cast;
    }

    throw new IllegalStateException("Domain does not support view: " + viewClass.getSimpleName());
  }

  @Override
  public <E extends Editor<T>> E requireEditor(Class<?> editorClass) {
    if(editorClass == ListEditor.class) {
      @SuppressWarnings("unchecked")
      E editor = (E)editor();

      return editor;
    }

    throw new IllegalStateException("Domain does not support editor: " + editorClass.getSimpleName());
  }

  /**
   * Creates a new editor for this domain.
   * <p>
   * Each call returns a new, independent editor. Editors never see each other's
   * edits, although all of them start from this domain.
   *
   * @return a new list editor, never {@code null}
   */
  public ListEditor<T> editor() {
    return new ListEditorImpl<>(this);
  }

  @Override
  public String toString() {
    return "ListDomain[includesNull=" + includesNull + "; size=" + items.size() + "]";
  }

  private IndexedView<T> indexedView() {
    IndexedView<T> view = indexedView;

    if(view == null) {
      indexedView = view = new ListIndexedView<>(items);
    }

    return view;
  }

  private static final class ListIndexedView<T> extends AbstractIndexedView<T> {
    private final List<T> items;

    ListIndexedView(List<T> items) {
      this.items = items;
    }

    @Override
    public T get(long index) {
      Objects.checkIndex(index, size());

      return items.get((int)index);
    }

    @Override
    public long indexOf(T value) {
      return items.indexOf(value);
    }

    @Override
    public long size() {
      return items.size();
    }

    @Override
    public List<T> asList() {
      return items;
    }
  }

  private static final class ListEditorImpl<T> implements ListEditor<T> {
    private final List<Consumer<DomainTransition<T>>> subscribers = new ArrayList<>();

    private BTreeList<T> items;
    private ListDomain<T> domain;

    private int batchDepth;
    private List<IndexedChange<T>> batchChanges;

    ListEditorImpl(ListDomain<T> domain) {
      this.domain = domain;
      this.items = domain.items.fork();
    }

    @Override
    public Domain<T> getDomain() {
      return domain;
    }

    @Override
    public long size() {
      return items.size();
    }

    @Override
    public T get(long index) {
      Objects.checkIndex(index, items.size());

      return items.get((int)index);
    }

    @Override
    public T set(long index, T element) {
      Objects.checkIndex(index, items.size());

      T previous = items.get((int)index);

      if(Objects.equals(previous, element)) {
        return previous;
      }

      items.set((int)index, element);

      if(batchDepth > 0) {
        batchChanges.add(new IndexedChange.Set<>(index, previous, element));

        return previous;
      }

      update(new Edit.Indexed<>(List.of(
        new IndexedChange.Set<>(index, previous, element)
      )));

      return previous;
    }

    @Override
    public void add(long index, T element) {
      Objects.checkIndex(index, items.size() + 1);

      items.add((int)index, element);

      if(batchDepth > 0) {
        batchChanges.add(new IndexedChange.Insert<>(index, Collections.singletonList(element)));

        return;
      }

      update(new Edit.Indexed<>(List.of(
        new IndexedChange.Insert<>(index, Collections.singletonList(element))
      )));
    }

    @Override
    public T remove(long index) {
      Objects.checkIndex(index, items.size());

      T removed = items.remove((int)index);

      if(batchDepth > 0) {
        batchChanges.add(new IndexedChange.Remove<>(index, Collections.singletonList(removed)));

        return removed;
      }

      update(new Edit.Indexed<>(List.of(
        new IndexedChange.Remove<>(index, Collections.singletonList(removed))
      )));

      return removed;
    }

    @Override
    public void clear() {
      if(items.isEmpty()) {
        return;
      }

      List<T> removed = items.snapshot();

      items.clear();

      if(batchDepth > 0) {
        batchChanges.add(new IndexedChange.Remove<>(0, removed));

        return;
      }

      update(new Edit.Indexed<>(List.of(
        new IndexedChange.Remove<>(0, removed)
      )));
    }

    @Override
    public boolean addAll(long index, Collection<? extends T> elements) {
      Objects.requireNonNull(elements, "elements");
      Objects.checkIndex(index, items.size() + 1);

      if(elements.isEmpty()) {
        return false;
      }

      List<T> inserted = ListDomain.snapshot(elements);

      items.addAll((int)index, inserted);

      publishChanges(List.of(new IndexedChange.Insert<>(index, inserted)));

      return true;
    }

    @Override
    public boolean setAll(Collection<? extends T> elements) {
      Objects.requireNonNull(elements, "elements");

      int currentSize = items.size();
      int incomingSize = elements.size();
      int common = Math.min(currentSize, incomingSize);
      boolean changed = currentSize != incomingSize;
      Iterator<? extends T> source = elements.iterator();
      List<IndexedChange<T>> changes = new ArrayList<>();
      ListIterator<T> target = items.listIterator();

      for(int index = 0; index < common; index++) {
        T element = source.next();
        T previous = target.next();

        if(!Objects.equals(previous, element)) {
          target.set(element);
          changes.add(new IndexedChange.Set<>(index, previous, element));
        }
      }

      if(currentSize > common) {
        List<T> removed = new ArrayList<>(currentSize - common);

        for(int index = 0; index < currentSize - common; index++) {
          removed.add(target.next());
          target.remove();
        }

        changes.add(new IndexedChange.Remove<>(common, removed));
      }
      else if(incomingSize > common) {
        List<T> added = new ArrayList<>(incomingSize - common);

        while(source.hasNext()) {
          T element = source.next();

          target.add(element);
          added.add(element);
        }

        changes.add(new IndexedChange.Insert<>(common, added));
      }

      publishChanges(changes);

      return changed || !changes.isEmpty();
    }

    @Override
    public boolean replaceRange(long from, long to, Collection<? extends T> elements) {
      Objects.requireNonNull(elements, "elements");
      Objects.checkFromToIndex(from, to, items.size());

      if(elements.isEmpty() && from == to) {
        return false;
      }

      int start = (int)from;
      int rangeSize = (int)(to - from);
      int incomingSize = elements.size();
      int matched = Math.min(rangeSize, incomingSize);
      List<IndexedChange<T>> changes = new ArrayList<>();
      ListIterator<T> target = items.listIterator(start);
      Iterator<? extends T> source = elements.iterator();

      for(int index = 0; index < matched; index++) {
        T previous = target.next();
        T element = source.next();

        if(!Objects.equals(previous, element)) {
          target.set(element);
          changes.add(new IndexedChange.Set<>(start + index, previous, element));
        }
      }

      if(rangeSize > matched) {
        int removeCount = rangeSize - matched;
        List<T> removed = new ArrayList<>(removeCount);

        for(int index = 0; index < removeCount; index++) {
          removed.add(target.next());
          target.remove();
        }

        changes.add(new IndexedChange.Remove<>(start + matched, removed));
      }
      else if(incomingSize > matched) {
        List<T> added = new ArrayList<>(incomingSize - matched);

        while(source.hasNext()) {
          T element = source.next();

          target.add(element);
          added.add(element);
        }

        changes.add(new IndexedChange.Insert<>(start + matched, added));
      }

      publishChanges(changes);

      return true;
    }

    @Override
    public boolean removeIf(Predicate<? super T> filter) {
      Objects.requireNonNull(filter, "filter");

      List<IndexedChange<T>> changes = new ArrayList<>();

      try {
        removeIfInternal(filter, changes);
      }
      catch(Throwable t) {
        publishChanges(changes);

        throw t;
      }

      publishChanges(changes);

      return !changes.isEmpty();
    }

    private void removeIfInternal(Predicate<? super T> filter, List<IndexedChange<T>> changes) {
      ListIterator<T> target = items.listIterator();
      int index = 0;
      int runStart = -1;
      List<T> removed = null;

      while(target.hasNext()) {
        T item = target.next();

        if(filter.test(item)) {
          if(removed == null) {
            runStart = index;
            removed = new ArrayList<>();
          }

          removed.add(item);
          target.remove();
        }
        else {
          if(removed != null) {
            changes.add(new IndexedChange.Remove<>(runStart, removed));
            removed = null;
          }

          index++;
        }
      }

      if(removed != null) {
        changes.add(new IndexedChange.Remove<>(runStart, removed));
      }
    }

    @Override
    public void replaceAll(UnaryOperator<T> operator) {
      Objects.requireNonNull(operator, "operator");

      List<IndexedChange<T>> changes = new ArrayList<>();

      try {
        replaceAllInternal(operator, changes);
      }
      catch(Throwable t) {
        publishChanges(changes);

        throw t;
      }

      publishChanges(changes);
    }

    private void replaceAllInternal(UnaryOperator<T> operator, List<IndexedChange<T>> changes) {
      ListIterator<T> target = items.listIterator();
      int index = 0;

      while(target.hasNext()) {
        T previous = target.next();
        T element = operator.apply(previous);

        if(!Objects.equals(previous, element)) {
          target.set(element);
          changes.add(new IndexedChange.Set<>(index, previous, element));
        }

        index++;
      }
    }

    private void publishChanges(List<IndexedChange<T>> changes) {
      if(changes.isEmpty()) {
        return;
      }

      if(batchDepth > 0) {
        batchChanges.addAll(changes);
      }
      else {
        update(new Edit.Indexed<>(changes));
      }
    }

    @Override
    public void batch(Runnable action) {
      Objects.requireNonNull(action, "action");

      boolean outer = batchDepth == 0;
      BTreeList<T> checkpoint = items.fork();
      List<IndexedChange<T>> changes = outer ? new ArrayList<>() : batchChanges;
      int changeCount = changes.size();

      if(outer) {
        batchChanges = changes;
      }

      batchDepth++;

      try {
        action.run();
      }
      catch(Throwable t) {
        items = checkpoint;
        changes.subList(changeCount, changes.size()).clear();

        throw t;
      }
      finally {
        batchDepth--;

        if(outer) {
          batchChanges = null;
        }
      }

      if(outer && !changes.isEmpty()) {
        update(new Edit.Indexed<>(changes));
      }
    }

    @Override
    public Subscription transitions(Consumer<DomainTransition<T>> consumer) {
      Objects.requireNonNull(consumer, "consumer");

      subscribers.add(consumer);

      return () -> subscribers.remove(consumer);
    }

    private void update(Edit<T> edit) {
      Domain<T> previous = domain;

      domain = new ListDomain<>(items.snapshot(), previous.allowsNull());

      publish(previous, edit);
    }

    private void publish(Domain<T> previous, Edit<T> edit) {
      if(!subscribers.isEmpty()) {
        DomainTransition<T> transition = new DomainTransition<>(previous, domain, edit);

        for(Consumer<DomainTransition<T>> subscriber : List.copyOf(subscribers)) {
          try {
            subscriber.accept(transition);
          }
          catch(Throwable t) {
            SubscriberSupport.report(t);
          }
        }
      }
    }
  }
}
