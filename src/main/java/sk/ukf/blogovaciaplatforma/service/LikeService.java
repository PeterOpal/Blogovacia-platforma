package sk.ukf.blogovaciaplatforma.service;

import sk.ukf.blogovaciaplatforma.dao.LikeRepository;
import sk.ukf.blogovaciaplatforma.entity.Like;

public interface LikeService {

    Like addLike(Like like);
    Like getLikeByPostAndUser(int postId, int userId);

     void deleteLike(int likeId);

}
