package sk.ukf.blogovaciaplatforma.service;

import sk.ukf.blogovaciaplatforma.entity.Follower;
import sk.ukf.blogovaciaplatforma.entity.User;

import java.util.List;

public interface FollowerService {
    boolean existsByUserIdAndAuthorId(int userId, int authorId);
    Follower save(Follower follower);
    void unfollowAuthor(int userId, int authorId);
    List<User> getAuthorsFollowedByUser(int userId);
    List<User> getReadersFollowingAuthor(int authorId);
    int countUsersFollowingAuthor(int authorId);
}
