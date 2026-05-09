package sk.ukf.blogovaciaplatforma.service;

import sk.ukf.blogovaciaplatforma.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<User> getAllUsers();

    Optional<User> getUserById(Integer id);

    Optional<User> findByEmail(String email);

    User saveUser(User user);
    User updateUser(User user);

    void deleteUser(Integer id);
    void changePassword(int id, String oldPass, String newPass, String confirmPass);
}
