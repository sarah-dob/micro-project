package at.htl.workloads.customer;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import javax.inject.Inject;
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
    @Transactional
    public void add(Customer customer) {
        entityManager.persist(customer);
    }

    @Override
    @Transactional
    public Customer update(Customer customer) {
        return entityManager.merge(customer);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Customer customer = entityManager.find(Customer.class, id);
        if (customer != null){
            entityManager.remove(customer);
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
