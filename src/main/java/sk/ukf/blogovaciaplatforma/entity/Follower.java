package sk.ukf.blogovaciaplatforma.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="followers")
public class Follower {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    //ukazujeme na seba
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    //ktory user sledujeme
    @ManyToOne
    @JoinColumn(name = "following_user_id", nullable = false)
    private User followingUser;

    @Column(name = "followed_at", nullable = false)
    private LocalDateTime followedAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getFollowedAt() {
        return followedAt;
    }

    public void setFollowedAt(LocalDateTime followedAt) {
        this.followedAt = followedAt;
    }

    public User getFollowingUser() {
        return followingUser;
    }

    public void setFollowingUser(User followingUser) {
        this.followingUser = followingUser;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
