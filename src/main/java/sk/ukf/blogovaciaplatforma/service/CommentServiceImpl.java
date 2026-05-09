package sk.ukf.blogovaciaplatforma.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.blogovaciaplatforma.dao.CommentRepository;
import sk.ukf.blogovaciaplatforma.entity.Comment;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;

    @Autowired
    public CommentServiceImpl(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    @Override
    @Transactional
    public Comment addComment(Comment comment) {
        return commentRepository.save(comment);
    }

    @Override
    public boolean hasCommented(int userId, int postId){
        return commentRepository.existsByUserIdAndPostId(userId, postId);
    }

    @Override
    public Comment getComment(int id){
        return commentRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void deleteComment(int id){
        commentRepository.deleteById(id);
    }

    @Override
    public List<Comment> getCommentsByReaderId(int readerId){
        Pageable pageable = PageRequest.of(0, 8);
        return commentRepository.getCommentsByReaderId(readerId, pageable);
    }
}
