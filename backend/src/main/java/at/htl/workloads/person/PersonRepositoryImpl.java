package at.htl.workloads.person;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import javax.inject.Inject;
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
    @Transactional
    public void add(Person person) {
        entityManager.persist(person);
    }

    @Override
    @Transactional
    public Person update(Person person) {
        return entityManager.merge(person);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Person person = entityManager.find(Person.class, id);
        if (person != null){
            entityManager.remove(person);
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
