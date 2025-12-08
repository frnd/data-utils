package es.frnd.tree;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class TreeTest {

  @Test
  public void test() {

    List<Person> persons;
    DateTimeFormatter formatter;
    formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    persons = new ArrayList<>();
    persons.add(new Person("Señor", LocalDate.parse("11-04-1979", formatter), Sex.MALE));
    persons.add(new Person("Niña", LocalDate.parse("30-10-2011", formatter), Sex.FEMALE));
    persons.add(new Person("Señora", LocalDate.parse("18-12-1985", formatter), Sex.FEMALE));
    persons.add(new Person("Lolo", LocalDate.parse("18-12-1980", formatter), null));
    persons.add(new Person("Lolailo", null, Sex.MALE));
    persons.add(new Person("Laloile", null, null));

    Resolver<Person, Sex> firstLevel = item -> item.sex;

    Resolver<Person, Integer> secondLevel = item -> {
      if (item.dob == null) {
        return null;
      }
      LocalDate today = LocalDate.now();
      return Period.between(item.dob, today).getYears();
    };

    List<Resolver<Person, ?>> resolvers = new ArrayList<>();
    resolvers.add(firstLevel);
    resolvers.add(secondLevel);
    Tree<Person> tree = new Tree<>(persons, resolvers);

    System.out.println(tree);

    assertEquals(3, tree.childCount()); // First level
    Node<Person> node;
    node = tree.getChildren().get(0); // Male elements
    assertEquals(2, node.childCount());

    node = tree.getChildren().get(1); // Female elements
    assertEquals(2, node.childCount());

    node = tree.getChildren().get(2); // null elements
    assertEquals(2, node.childCount());
  }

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
      return "Person [name=" + name + ", dob=" + dob + ", sex=" + sex + "]";
    }
  }

  /*
   * First Level
   */
  enum Sex {
    MALE, FEMALE
  }

  /*
   * Second Level
   */
  enum LegalDOBStatus {
    CHILDHOOD, ADULTHOOD
  }
}
