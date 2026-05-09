package sk.ukf.blogovaciaplatforma.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.blogovaciaplatforma.dao.LikeRepository;
import sk.ukf.blogovaciaplatforma.entity.Like;

@Service
public class LikeServiceImpl implements LikeService {
    private final LikeRepository likeRepository;

    @Autowired
    public LikeServiceImpl(LikeRepository likeRepository) {
        this.likeRepository = likeRepository;
    }

    @Override
    @Transactional
    public Like addLike(Like like) {
        return likeRepository.save(like);
    }

    @Override
    public Like getLikeByPostAndUser(int postId, int userId) {
        return likeRepository.findByPostIdAndUserId(postId, userId)
                .orElse(null);
    }

    @Override
    @Transactional
    public void deleteLike(int likeId) {
        likeRepository.deleteById(likeId);
    }
}
