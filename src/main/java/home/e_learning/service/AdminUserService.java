package home.e_learning.service;

import home.e_learning.entity.Role;
import home.e_learning.entity.User;
import home.e_learning.repository.RoleDao;
import home.e_learning.repository.UserDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
@Service
@RequiredArgsConstructor
@Transactional
public class AdminUserService {

    private final UserDao userDao;
    private final RoleDao roleDao;

    public long getUserCount() {
        return userDao.countUsers();
    }

    public long getRoleCount(String roleName) {
        return roleDao.countUsersByRole(roleName);
    }

    public List<User> getLatestUsers() {
        return userDao.findLatestUsers(5);
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    public List<Role> getAllRoles() {
        return roleDao.findAllRoles();
    }

    public User getUser(Long id) {
        return userDao.findById(id);
    }

    public void updateUserRoles(Long userId, List<Long> roleIds) {

        User user = userDao.findById(userId);

        List<Role> roles = roleDao.findAllRoles()
                .stream()
                .filter(r -> roleIds.contains(r.getId()))
                .toList();

        user.setRoles(new HashSet<>(roles));

        userDao.updateUser(user);
    }

    public void deleteUser(Long id) {
        userDao.delete(id);
    }
}