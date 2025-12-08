# data-utils

A small collection of Java utilities and examples for learning and experimenting with simple data
structures: a categorization Matrix and a hierarchical Tree builder.

This README documents the public API and usage patterns found in `src/main/java/es/frnd` (matrix and
tree packages), with short examples taken from the unit tests.

## Overview

- es.frnd.matrix: a generic two-axis categorization Matrix. You can categorize objects by two
  independent axes (row and column). Cells hold the list of items that belong to the corresponding
  row/column pair and expose an accumulated value computed by an Accumulator.
- es.frnd.tree: a small utility to build a hierarchical tree from a flat list of elements using one
  or more `Resolver`s (functions that extract a key / grouping value from each element).

Both components are intentionally lightweight.

### Categorization Matrix

Organizes items from a list into a table-like structure by creating a two-dimensional contingency
table.

Classifies items along two axes (rows and columns) based on provided resolver functions. Each item
is placed in the appropriate cell determined by its row and column classifications.

#### Parameters

- **items** `Array` - The list of items to categorize
- **rowResolver** `Function` - Function that determines the row classification for each item
- **columnResolver** `Function` - Function that determines the column classification for each item

#### Returns

`Matrix` - A two-dimensional matrix where keys are row/column values and values are arrays of
categorized items

#### Example

Matrix organization by age group and gender. From the following table of persons:

| Name    | Date of Birth | Sex    |
|---------|---------------|--------|
| Señor   | 11-04-1973    | MALE   |
| Niña    | 30-10-2011    | FEMALE |
| Señora  | 18-12-1985    | FEMALE |
| Lolo    | 18-12-1980    | null   |
| Lolailo | null          | MALE   |
| Laloile | null          | null   |

A matrix is created categorizing the items in the respective columns.

|        | null | CHILDHOOD | ADULTHOOD |
|--------|------|-----------|-----------|
| null   | 1    |           | 1         |
| MALE   | 1    |           | 1         |
| FEMALE |      | 1         | 1         |

### Tree

## Package summary

- es.frnd.matrix
    - Matrix<R,C,T,V> — main interface. Generic matrix API: put, get, row/column views, totals and
      iteration over cells.
    - Matrix.Cell<T,V> — inner interface representing a cell (items + accumulated value).
    - Matrix.Accumulator<T,V> — interface for computing a cell value from its list of items.
    - Matrix.Resolver<T,Axis> — interface used to map items to row/column axis keys.
    - AbstractMatrix<R,C,T,V> — partial implementation backing the matrix with maps and lists.
    - generic.GenericMatrix<R,C,T,V> — a concrete implementation that uses HashMap/ArrayList and a
      provided `Accumulator` and `Resolver`s.
    - es.frnd.matrix.additive
        - Accumulator<T,V> — base class for accumulators that rely on a `PropertyResolver`.
        - PropertyResolver<T,V> — helper interface that extracts a numeric/aggregate property from
          an item.

- es.frnd.tree
    - Resolver<T,R extends Comparable<R>> — functional interface used to extract grouping keys.
    - Node<T> — tree node containing data and children. The constructor groups elements using a
      sequence of resolvers.
    - Tree<T> — root node derived from `Node`, built from a list of elements and a list of
      resolvers.

## Key classes and responsibilities

- Matrix (interface)
    - put(T item) / putAll(Collection<T>) — categorize items into cells computed by the resolvers.
    - get(row, column) — returns a `Cell` (may return an empty cell when no items exist).
    - totalRow(rowKey) / totalColumn(columnKey) — aggregate cell for totals by row/column.
    - rowMap(), columnMap(), cellSet(), rowKeySet(), columnKeySet(), getItems()

- GenericMatrix
    - Concrete implementation that requires three collaborators in the constructor:
        - Resolver<T,R> rowResolver
        - Resolver<T,C> colResolver
        - Accumulator<T,V> accumulator
    - Cells are simple lists of items; the accumulator produces the cell's aggregated value.

- Tree
    - Built by passing a list of elements and a list of resolvers. Each resolver describes one
      hierarchical level. The ordering and grouping are determined by the resolvers and `Comparable`
      keys returned by them.

## Usage examples (simplified)

1) Matrix example (counting items per row/column):

```text
// Define resolvers and accumulator
class SexResolver implements Matrix.Resolver<Person, Sex> {
    public Sex resolve(Person p) { return p.sex; }
}

class DateResolver implements Matrix.Resolver<Person, LegalDOBStatus> {
    public LegalDOBStatus resolve(Person p) { /* compute CHILDHOOD/ADULTHOOD based on dob */ }
}

class CountAccumulator implements Matrix.Accumulator<Person, Integer> {
    public Integer accumulate(java.util.List<Person> items) { return items == null ? 0 : items.size(); }
}

// Create and use the matrix
Matrix<Sex, LegalDOBStatus, Person, Integer> matrix =
    new es.frnd.matrix.generic.GenericMatrix<>(new SexResolver(), new DateResolver(), new CountAccumulator());

matrix.putAll(personList);
es.frnd.matrix.Matrix.Cell<Person, Integer> cell = matrix.get(Sex.MALE, LegalDOBStatus.ADULTHOOD);
Integer count = cell.getValue();
```

See `SimpleMatrixTest` for a full working example and assertions.

2) Tree example (group elements by multiple levels):

```text
// First-level resolver (e.g. by sex)
Resolver<Person, Sex> firstLevel = item -> item.sex;
// Second-level resolver (e.g. by computed age)
Resolver<Person, Integer> secondLevel = item -> { /* compute age or return null */ };

List<Resolver<Person, ?>> resolvers = java.util.Arrays.asList(firstLevel, secondLevel);
Tree<Person> tree = new es.frnd.tree.Tree<>(personList, resolvers);
System.out.println(tree);
```

See `TreeTest` for a complete example.

## Build & Test

This is a Maven project. The `pom.xml` sets the Java source/target to 1.6 and has test-scoped
dependencies on JUnit and Joda-Time.

Common commands:

```bash
mvn clean compile
mvn test
mvn package
```

To generate Javadoc (optional):

```bash
mvn javadoc:javadoc
```

Notes:

- Tests use JUnit 4.11 and Joda-Time for date calculations (test scope only).
- The project source/target is configured for Java 1.6 in `pom.xml`. You can build with newer JDKs,
  but ensure Maven uses a compatible target if you rely on legacy platforms.

## Where to look next

- Implementation: `src/main/java/es/frnd/matrix` and `src/main/java/es/frnd/tree`.
- Usage examples & tests: `src/test/java/es/frnd/matrix/impl/matrix/SimpleMatrixTest.java` and
  `src/test/java/es/frnd/tree/TreeTest.java`.

## Contributing

Contributions are welcome. Typical workflow:

1. Fork the repo
2. Create a feature branch
3. Add tests for new behavior
4. Send a pull request

## License

This project includes an MIT license (see `LICENSE`).
