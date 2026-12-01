package at.htl.workloads.customer;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import jakarta.inject.Inject;
import java.util.List;

@ApplicationScoped
public class CustomerRepositoryImpl implements CustomerRepository{

    @Inject
    EntityManager entityManager;

    @Override
    public List<Customer> findAll() {
        return entityManager.createQuery("select c from Customer c", Customer.class)
                .getResultList();
    }

    @Override
    public Customer findById(Long id) {
        return entityManager.find(Customer.class, id);
    }

    @Override
    public void add(Customer customer) {
        entityManager.persist(customer);
    }

    @Override
    public Customer update(Customer customer) {
        var merged = entityManager.merge(customer);
        entityManager.flush();
        return merged;
    }

    @Override
    public void deleteById(Long id) {
        Customer customer = entityManager.find(Customer.class, id);
        if (customer != null){
            entityManager.remove(customer);
            entityManager.flush();
        }
    }

    @Override
    public List<Customer> findByEmail(String email) {
        return entityManager
                .createQuery("select e from Customer e where e.email = :email", Customer.class)
                .setParameter("email", email)
                .getResultList();
    }
}
