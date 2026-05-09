package sk.ukf.blogovaciaplatforma.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.blogovaciaplatforma.dao.FollowerRepository;
import sk.ukf.blogovaciaplatforma.entity.Follower;
import sk.ukf.blogovaciaplatforma.entity.User;

import java.util.List;

@Service
public class FollowerServiceImpl implements FollowerService {
    private final FollowerRepository followerRepository;

    @Autowired
    public FollowerServiceImpl(FollowerRepository followerRepository) {
        this.followerRepository = followerRepository;
    }

    @Override
    public boolean existsByUserIdAndAuthorId(int userId, int authorId) {
        return followerRepository.existsByUserIdAndAuthorId(userId, authorId);
    }

    @Override
    @Transactional
    public Follower save(Follower follower) {
        return followerRepository.save(follower);
    }

    @Override
    @Transactional
    public void unfollowAuthor(int userId, int authorId) {
        followerRepository.deleteByUserIdAndAuthorId(userId, authorId);
    }

    @Override
    public List<User> getAuthorsFollowedByUser(int userId){
        return followerRepository.getAuthorsFollowedByUser(userId);
    }

    @Override
    public List<User> getReadersFollowingAuthor(int authorId){
        return followerRepository.getReadersFollowingAuthor(authorId);
    }

    @Override
    public int countUsersFollowingAuthor(int authorId){
        return followerRepository.countUsersFollowingAuthor(authorId);
    }
}
