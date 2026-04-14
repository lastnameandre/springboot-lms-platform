package home.e_learning.repository;

import home.e_learning.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
@Transactional
public class UserDao {

    @PersistenceContext
    private EntityManager em;

    public User findByUsername(String username) {
        TypedQuery<User> query = em.createQuery(
                "select u from User u where u.username = :username",
                User.class);

        query.setParameter("username", username);

        List<User> users = query.getResultList();

        if (users.size() > 0) {
            return users.get(0);
        }

        return null;
    }

    public void save(User user) {
        em.persist(user);
    }

    public void updateUser(User user) {
        em.merge(user);
    }


    public long countUsers() {
        return em.createQuery(
                "SELECT COUNT(u) FROM User u",
                Long.class
        ).getSingleResult();
    }

    public List<User> findLatestUsers(int limit) {
        return em.createQuery(
                        "SELECT u FROM User u ORDER BY u.id DESC",
                        User.class
                )
                .setMaxResults(limit)
                .getResultList();
    }

    public List<User> findAll() {
        return em.createQuery(
                "SELECT u FROM User u ORDER BY u.id",
                User.class
        ).getResultList();
    }

    public User findById(Long id) {
        return em.find(User.class, id);
    }

    public void delete(Long id) {
        User user = em.find(User.class, id);

        if (user != null) {
            em.remove(user);
        }
    }
}