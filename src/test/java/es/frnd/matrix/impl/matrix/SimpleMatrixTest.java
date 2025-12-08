package es.frnd.matrix.impl.matrix;

import static java.lang.Integer.valueOf;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.frnd.matrix.Matrix;
import es.frnd.matrix.Matrix.Cell;
import es.frnd.matrix.Matrix.Resolver;
import es.frnd.matrix.generic.GenericMatrix;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

public class SimpleMatrixTest {

  /*
   * Bean to categorize
   */
  static class Person {

    String name;
    LocalDate dob;
    Sex sex;

    public Person(String name, LocalDate dob, Sex sex) {
      this.name = name;
      this.dob = dob;
      this.sex = sex;
    }

    @Override
    public String toString() {
      return "Person [" + name + "]";
    }


  }

  /*
   * Rows
   */
  enum Sex {
    MALE, FEMALE
  }

  /*
   * Column
   */
  enum LegalDOBStatus {
    CHILDHOOD, ADULTHOOD
  }

  /*
   * Column resolver.
   */
  static class SexResolver implements Resolver<Person, Sex> {

    public Sex resolve(Person person) {
      return person.sex;
    }
  }

  /*
   * Row resolver.
   */
  static class DateResolver implements Resolver<Person, LegalDOBStatus> {

    private static final int AMOUNTOFYEARS = 18;

    public LegalDOBStatus resolve(Person person) {
      if (person.dob == null) {
        return null;
      }
      java.time.LocalDate today = java.time.LocalDate.now();
      return person.dob.plusYears(AMOUNTOFYEARS).isAfter(today) ? LegalDOBStatus.CHILDHOOD
          : LegalDOBStatus.ADULTHOOD;
    }

  }

  static class CountAccumulator implements Matrix.Accumulator<Person, Integer> {

    public Integer accumulate(List<Person> items) {
      return items != null ? items.size() : 0;
    }
  }

  @Test
  public void simpleMatrix() {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter;
    formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    persons.add(new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE));
    persons.add(new Person("Niña", LocalDate.parse("30-10-2011", formatter), Sex.FEMALE));
    persons.add(new Person("Señora", LocalDate.parse("18-12-1985", formatter), Sex.FEMALE));
    persons.add(new Person("Lolo", LocalDate.parse("18-12-1980", formatter), null));
    persons.add(new Person("Lolailo", null, Sex.MALE));
    persons.add(new Person("Laloile", null, null));

    matrix = new GenericMatrix<>(
        new SexResolver(),
        new DateResolver(),
        new CountAccumulator());

    matrix.putAll(persons);

    System.out.println(matrix);

    Cell<Person, Integer> cell;
    cell = matrix.get(Sex.MALE, LegalDOBStatus.CHILDHOOD);
    assertNotNull(cell);
    assertNull(cell.getValue());

    cell = matrix.get(Sex.MALE, LegalDOBStatus.ADULTHOOD);
    assertNotNull(cell);
    assertEquals(valueOf(1), cell.getValue());

    cell = matrix.get(Sex.FEMALE, LegalDOBStatus.ADULTHOOD);
    assertNotNull(cell);
    assertEquals(valueOf(1), cell.getValue());

    cell = matrix.get(Sex.FEMALE, LegalDOBStatus.CHILDHOOD);
    assertNotNull(cell);
    assertEquals(valueOf(1), cell.getValue());

    Collection<Person> matrixItems = matrix.getItems();
    //System.out.println(matrixItems);
    assertNotNull(matrixItems);
    assertEquals(persons.size(), matrixItems.size());
    assertArrayEquals(persons.toArray(), matrixItems.toArray());

    Set<Cell<Person, Integer>> cellSet = matrix.cellSet();
    int expectedSize = cellSet.size();
    assertEquals(9, expectedSize);
    int actualSize = 0;
    for (Cell<Person, Integer> c : cellSet) {
      //System.out.println(c.getValue());
      actualSize++;
      assertNotNull(c);
    }
    assertEquals(expectedSize, actualSize);

  }

  @Test
  public void simpleMatrixCellSet() {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter;
    formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    persons.add(new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE));
    persons.add(new Person("Pepe", LocalDate.parse("11-04-1978", formatter), Sex.MALE));

    matrix = new GenericMatrix<>(
        new SexResolver(),
        new DateResolver(),
        new CountAccumulator());

    matrix.putAll(persons);

    Set<Cell<Person, Integer>> cellSet = matrix.cellSet();
    int expectedSize = cellSet.size();
    assertEquals(1, expectedSize);
    int actualSize = 0;
    for (Cell<Person, Integer> c : cellSet) {
      //System.out.println(c.getValue());
      actualSize++;
      assertNotNull(c);
    }
    assertEquals(expectedSize, actualSize);

  }

  @Test
  public void testContainsItem() throws Exception {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    Person fernando = new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE);
    persons.add(fernando);
    Person pepe = new Person("Pepe", LocalDate.parse("11-04-1978", formatter), Sex.MALE);
    persons.add(pepe);
    Person lolo = new Person("Lolo", LocalDate.parse("11-04-1978", formatter), Sex.MALE);

    matrix = new GenericMatrix<>(new SexResolver(),
        new DateResolver(), new CountAccumulator());

    matrix.putAll(persons);

    assertTrue(matrix.contains(fernando));
    assertTrue(matrix.contains(pepe));
    assertFalse(matrix.contains(lolo));
  }

  @Test
  public void testContainsRowColumn() throws Exception {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    persons.add(new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE));
    persons.add(new Person("Pepe", LocalDate.parse("11-04-1978", formatter), Sex.MALE));

    matrix = new GenericMatrix<>(new SexResolver(),
        new DateResolver(), new CountAccumulator());

    matrix.putAll(persons);

    assertTrue(matrix.contains(Sex.MALE, LegalDOBStatus.ADULTHOOD));
    assertFalse(matrix.contains(Sex.MALE, LegalDOBStatus.CHILDHOOD));
  }

  @Test
  public void testContainsRow() throws Exception {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    persons.add(new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE));
    persons.add(new Person("Pepe", LocalDate.parse("11-04-1978", formatter), Sex.MALE));

    matrix = new GenericMatrix<>(new SexResolver(),
        new DateResolver(), new CountAccumulator());

    matrix.putAll(persons);

    assertTrue(matrix.containsRow(Sex.MALE));
    assertFalse(matrix.containsRow(Sex.FEMALE));


  }

  @Test
  @Disabled("temporarily skipping this test, method not implemented yet")
  public void testContainsColumn() throws Exception {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    persons.add(new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE));
    persons.add(new Person("Pepe", LocalDate.parse("11-04-1978", formatter), Sex.MALE));

    matrix = new GenericMatrix<>(new SexResolver(),
        new DateResolver(), new CountAccumulator());

    matrix.putAll(persons);

    assertTrue(matrix.containsColumn(LegalDOBStatus.ADULTHOOD));
    assertFalse(matrix.containsColumn(LegalDOBStatus.CHILDHOOD));
  }

  @Test
  public void testSize() throws Exception {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    persons.add(new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE));
    persons.add(new Person("Pepe", LocalDate.parse("11-04-1978", formatter), Sex.MALE));

    matrix = new GenericMatrix<>(new SexResolver(),
        new DateResolver(), new CountAccumulator());

    matrix.putAll(persons);

    assertEquals(2, matrix.size());
  }

  @Test
  public void testEmpty() throws Exception {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    persons.add(new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE));
    persons.add(new Person("Pepe", LocalDate.parse("11-04-1978", formatter), Sex.MALE));

    matrix = new GenericMatrix<>(new SexResolver(),
        new DateResolver(), new CountAccumulator());

    assertTrue(matrix.isEmpty());

    matrix.putAll(persons);

    assertFalse(matrix.isEmpty());
  }

  @Test
  @Disabled("temporarily skipping this test, method not implemented yet")
  public void testClear() throws Exception {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    Person fernando = new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE);
    Person pepe = new Person("Pepe", LocalDate.parse("11-04-1978", formatter), Sex.MALE);
    persons.add(fernando);
    persons.add(pepe);

    matrix = new GenericMatrix<>(new SexResolver(),
        new DateResolver(), new CountAccumulator());

    assertTrue(matrix.isEmpty());

    matrix.putAll(persons);
    assertFalse(matrix.isEmpty());

    matrix.clear();
    assertTrue(matrix.isEmpty());
    assertTrue(matrix.getItems().isEmpty());
    assertFalse(matrix.containsColumn(LegalDOBStatus.ADULTHOOD));
    assertFalse(matrix.containsColumn(LegalDOBStatus.CHILDHOOD));
    assertFalse(matrix.containsRow(Sex.FEMALE));
    assertFalse(matrix.containsRow(Sex.MALE));
    assertFalse(matrix.contains(fernando));
    assertFalse(matrix.contains(pepe));
  }

  @Test
  public void testRemove() throws Exception {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    Person fernando = new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE);
    Person pepe = new Person("Pepe", LocalDate.parse("11-04-1978", formatter), Sex.MALE);
    persons.add(fernando);
    persons.add(pepe);

    matrix = new GenericMatrix<>(new SexResolver(),
        new DateResolver(), new CountAccumulator());

    assertTrue(matrix.isEmpty());

    matrix.putAll(persons);
    assertFalse(matrix.isEmpty());

    matrix.remove(pepe);
    assertEquals(1, matrix.size());
  }

  @Test
  @Disabled("temporarily skipping this test")
  public void testRemoveAll() throws Exception {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    Person fernando = new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE);
    Person pepe = new Person("Pepe", LocalDate.parse("11-04-1978", formatter), Sex.MALE);
    persons.add(fernando);
    persons.add(pepe);

    matrix = new GenericMatrix<>(new SexResolver(),
        new DateResolver(), new CountAccumulator());

    assertTrue(matrix.isEmpty());

    matrix.putAll(persons);
    assertFalse(matrix.isEmpty());

    matrix.removeAll(persons);
    assertEquals(0, matrix.size());
    assertTrue(matrix.isEmpty());
    assertTrue(matrix.getItems().isEmpty());
    assertFalse(matrix.containsColumn(LegalDOBStatus.ADULTHOOD));
    assertFalse(matrix.containsColumn(LegalDOBStatus.CHILDHOOD));
    assertFalse(matrix.containsRow(Sex.FEMALE));
    assertFalse(matrix.containsRow(Sex.MALE));
    assertFalse(matrix.contains(fernando));
    assertFalse(matrix.contains(pepe));
  }

  @Test
  public void testTotalRowColumn() throws Exception {
    List<Person> persons;
    Matrix<Sex, LegalDOBStatus, Person, Integer> matrix;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    Person fernando = new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE);
    Person pepe = new Person("Pepe", LocalDate.parse("11-04-1978", formatter), Sex.MALE);
    persons.add(fernando);
    persons.add(pepe);

    matrix = new GenericMatrix<>(new SexResolver(),
        new DateResolver(), new CountAccumulator());

    assertTrue(matrix.isEmpty());

    matrix.putAll(persons);
    assertFalse(matrix.isEmpty());

    Cell<Person, Integer> totalColumn = matrix.totalColumn(LegalDOBStatus.ADULTHOOD);
    Cell<Person, Integer> totalRow = matrix.totalRow(Sex.MALE);

    assertEquals(2, totalColumn.getItems().size());
    assertEquals(2, totalRow.getItems().size());
  }
}
