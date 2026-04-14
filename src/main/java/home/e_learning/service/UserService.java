package home.e_learning.service;

import home.e_learning.entity.Role;
import home.e_learning.repository.RoleDao;
import home.e_learning.repository.UserDao;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import home.e_learning.entity.User;
import java.util.Set;

@Service
@Transactional
public class UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final RoleDao roleDao;

    public UserService(UserDao userDao, PasswordEncoder passwordEncoder, RoleDao roleDao) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.roleDao = roleDao;
    }

    public void registerPlain(User user) {
        user.setPassword("{plain}" + user.getPassword());
        Role role = roleDao.findRoleByRoleName("USER");
        user.setRoles(Set.of(role));
        userDao.save(user);
    }

    public void registerSecure(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Role role = roleDao.findRoleByRoleName("USER");
        user.setRoles(Set.of(role));
        userDao.save(user);
    }

    public User findByUsername(String name) {
        return userDao.findByUsername(name);
    }
    @Transactional
    public void updateUser(User user) {
        userDao.updateUser(user);
    }
}

