package sk.ukf.blogovaciaplatforma.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sk.ukf.blogovaciaplatforma.entity.Category;
import sk.ukf.blogovaciaplatforma.entity.Post;
import sk.ukf.blogovaciaplatforma.entity.User;
import sk.ukf.blogovaciaplatforma.service.CategoryService;
import sk.ukf.blogovaciaplatforma.service.FollowerService;
import sk.ukf.blogovaciaplatforma.service.PostService;

import java.util.List;
import java.util.Optional;

@RestController
public class ApiController {
    private final CategoryService categoryService;
    private final PostService postService;
    private final FollowerService followerService;

    public ApiController(CategoryService categoryService, PostService postService, FollowerService followerService) {
        this.categoryService = categoryService;
        this.postService = postService;
        this.followerService = followerService;
    }

    /*@GetMapping("/api/posts")
    public List<Post> getPosts() {
        return postService.getActivePosts();
    }*/

    @GetMapping("/api/post/{id}")
    public Post getPost(@PathVariable int id) {
        Optional<Post> post=postService.getPostById(id);
        return post.orElse(null);
    }

    @GetMapping("/api/getrecommended")
    public List<Post> getRecommendedPosts(@RequestParam int categoryId, @RequestParam int excludePostId) {
        return postService.getRecommendedPosts(categoryId, excludePostId);
    }

    @GetMapping("/api/categories")
    public List<Category> getCategories() {
        return categoryService.getAllCategories();
    }

    @GetMapping("/api/followingUsers/{userId}")
    public List<User> getAuthorsFollowedByUser(@PathVariable int userId) {
        return followerService.getAuthorsFollowedByUser(userId);
    }
}
