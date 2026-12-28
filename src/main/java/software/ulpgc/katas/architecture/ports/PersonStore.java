package software.ulpgc.katas.architecture.ports;

import software.ulpgc.katas.architecture.model.Person;

import java.util.List;

public interface PersonStore {
    void store(List<Person> personList);
    void store(Person person);
    List<Person> loadAll();
    Person load(int id);
}
