package sk.ukf.blogovaciaplatforma.service;

import sk.ukf.blogovaciaplatforma.entity.Comment;

import java.util.List;

public interface CommentService {
    Comment addComment(Comment comment);
    boolean hasCommented(int userId, int commentId);
    Comment getComment(int commentId);
    void deleteComment(int commentId);
    List<Comment> getCommentsByReaderId(int readerId);
}
