package software.ulpgc.katas.architecture.ports;

import software.ulpgc.katas.architecture.model.Person;

import java.util.List;

public interface PersonStore {
    void storeAll(Person person);
    void store(List<Person> personList);
    List<Person> loadAll();
    Person load(int id);
}
