package at.htl.workloads.person;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import jakarta.inject.Inject;
import java.util.List;

@ApplicationScoped
public class PersonRepositoryImpl implements PersonRepository{

    @Inject
    EntityManager entityManager;

    @Override
    public List<Person> findAll() {
        return entityManager
                .createQuery("select p from Person p", Person.class)
                .getResultList();
    }

    @Override
    public Person findById(Long id) {
        return entityManager.find(Person.class, id);
    }

    @Override
    public void add(Person person) {
        entityManager.persist(person);
    }

    @Override
    public Person update(Person person) {
        var merged = entityManager.merge(person);
        entityManager.flush();
        return merged;
    }

    @Override
    public void deleteById(Long id) {
        Person person = entityManager.find(Person.class, id);
        if (person != null){
            entityManager.remove(person);
            entityManager.flush();
        }
    }

    @Override
    public List<Person> findByEmail(String email) {
        return entityManager
                .createQuery("select p from Person p where p.email = :email", Person.class)
                .setParameter("email", email)
                .getResultList();
    }
}
