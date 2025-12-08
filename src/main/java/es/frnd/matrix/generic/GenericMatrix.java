/*
 * The MIT License
 *
 * Copyright 2013 Fernando González.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package es.frnd.matrix.generic;

import es.frnd.matrix.AbstractMatrix;
import es.frnd.matrix.Matrix;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sorted by the natural sorting of the row and column headers.
 *
 * @param <T>
 * @param <V>
 * @param <R>
 * @param <C>
 * @author Fernando Gonzalez
 */
public class GenericMatrix<R, C, T, V> extends AbstractMatrix<R, C, T, V> implements
    Matrix<R, C, T, V> {

  private final Resolver<T, R> rowResolver;
  private final Resolver<T, C> colResolver;
  private final Accumulator<T, V> accumulator;

  public GenericMatrix(Resolver<T, R> rowResolver, Resolver<T, C> colResolver,
      Accumulator<T, V> accumulator) {
    super(new HashMap<>(),
        new ArrayList<>(),
        new HashMap<>(),
        new HashMap<>(),
        new Cell<>(accumulator));
    this.rowResolver = rowResolver;
    this.colResolver = colResolver;
    this.accumulator = accumulator;
  }

  static class Cell<T, V> implements Matrix.Cell<T, V> {

    private final Accumulator<T, V> accumulator;
    private V value;
    private List<T> items;

    public Cell(Accumulator<T, V> accumulator) {
      this.accumulator = accumulator;
      items = new ArrayList<>();
    }

    public void add(T item) {
      items.add(item);
      accumulate();
    }

    /*
     * This method is for internal use only. Will add an item without
     * calling to Cell.accumulate()
     */
    void addInternal(T item) {
      items.add(item);
    }

    public void accumulate() {
      value = accumulator.accumulate(items);
    }

    /**
     * @return the value
     */
    public V getValue() {
      return value;
    }

    /**
     * @return the items
     */
    public List<T> getItems() {
      return items;
    }

    @Override
    public void clear() {
      items.clear();
      value = null;
    }
  }

  @Override
  protected Resolver<T, R> getRowResolver() {
    return rowResolver;
  }

  @Override
  protected Resolver<T, C> getColResolver() {
    return colResolver;
  }

  @Override
  protected Matrix.Cell<T, V> createCell() {
    return new Cell<>(accumulator);
  }

  @Override
  protected Map<C, Matrix.Cell<T, V>> createBackingMap() {
    return new HashMap<>();
  }
}
