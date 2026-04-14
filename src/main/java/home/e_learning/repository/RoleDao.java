package home.e_learning.repository;

import home.e_learning.entity.Role;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Repository
@Transactional
public class RoleDao {

    @PersistenceContext
    private EntityManager entityManager;

    public Role findRoleByRoleName(String roleName) {
        List<Role> roles = entityManager.createQuery(
                        "SELECT r FROM Role r WHERE r.name = :name",
                        Role.class
                )
                .setParameter("name", roleName)
                .getResultList();

        return roles.isEmpty() ? null : roles.get(0);
    }

    public List<Role> findAllRoles() {
        return entityManager.createQuery(
                "SELECT r FROM Role r",
                Role.class
        ).getResultList();
    }

    public long countUsersByRole(String roleName) {
        return entityManager.createQuery(
                        "SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = :name",
                        Long.class
                )
                .setParameter("name", roleName)
                .getSingleResult();
    }
}
