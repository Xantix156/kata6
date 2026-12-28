package software.ulpgc.katas.architecture.ports;

import software.ulpgc.katas.architecture.model.Person;

import java.io.Closeable;
import java.util.List;

public interface PersonStore extends Closeable {
    void store(List<Person> personList);
    void store(Person person);
    List<Person> loadAll();
    Person load(int id);
}
