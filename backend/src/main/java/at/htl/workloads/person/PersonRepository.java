package at.htl.workloads.person;

import java.util.List;

public interface PersonRepository {

    List<Person> findAll();

    Person findById(Long id);

    void add(Person person);

    Person update(Person person);

    void deleteById(Long id);

    List<Person> findByEmail(String email);
}
