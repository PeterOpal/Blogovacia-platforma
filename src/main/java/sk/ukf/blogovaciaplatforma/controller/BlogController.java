package sk.ukf.blogovaciaplatforma.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.blogovaciaplatforma.config.CustomUserDetails;
import sk.ukf.blogovaciaplatforma.entity.*;
import sk.ukf.blogovaciaplatforma.service.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Controller
public class BlogController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private PostService postService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserService userService;

    @Autowired
    private LikeService likeService;

    @Autowired
    private FollowerService followerService;

    @GetMapping("/")
    public String viewHomePage(Model model, @RequestParam(defaultValue = "0") int page) {
        List<Category> categoryList = categoryService.getAllCategories();
        Page<Post> postList = postService.getActivePosts(page, 3);
        //Collections.reverse(postList);

        model.addAttribute("categories", categoryList);
        model.addAttribute("posts", postList);
        model.addAttribute("activePage", "index");
        model.addAttribute("currentPage", (int)page);
        model.addAttribute("totalPages", postList.getTotalPages());

        return "index";
    }

    @GetMapping("/o-platforme")
    public String viewAboutUsPage(Model model) {
        model.addAttribute("activePage", "about-us");
        return "pages/about-us";
    }

    @GetMapping("/kategoria/{categoryId}")
    public String viewCategoryPage(@PathVariable int categoryId, Model model, @RequestParam(defaultValue = "0") int page) {
        Page<Post> postList = postService.findByCategoryId(categoryId, page, 3);
        Optional<Category> category = categoryService.getCategoryById(categoryId);

        if(category.isPresent()) {
            model.addAttribute("categoryName", category.get().getCategoryName());
            model.addAttribute("categoryDescription", category.get().getCategoryDescription());
            model.addAttribute("posts", postList.getContent().isEmpty() ? null : postList);
            model.addAttribute("activePage", "index");
            model.addAttribute("currentPage", (int)page);
            model.addAttribute("totalPages", postList.getTotalPages());
            model.addAttribute("categoryId", categoryId);
            model.addAttribute("searchPagination", false);
        } else{
            return "error";
        }

        return "index";
    }

    @GetMapping("/vyhladavanie")
    public String searchPosts(@RequestParam String keyword, @RequestParam Integer catId, @RequestParam(defaultValue = "0") int page, Model model) {
        Page<Post> postPage = null;

        if (catId !=null  && catId > 0) {
            postPage = postService.searchByTitleAndCategory(keyword, catId, page, 3);
            Optional<Category> category = categoryService.getCategoryById(catId);
            if(category.isPresent()) {
                model.addAttribute("categoryName", category.get().getCategoryName());
                model.addAttribute("categoryDescription", category.get().getCategoryDescription());
                model.addAttribute("searchPagination", true);
            }
        } else {
            postPage = postService.searchByTitle(keyword, page, 3);
            model.addAttribute("searchPagination", false);
        }

            model.addAttribute("posts", postPage.getContent());
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", postPage.getTotalPages());
            model.addAttribute("keyword", keyword);
            model.addAttribute("categoryId", catId);
            model.addAttribute("activePage", "index");

        return "index";
    }

    @GetMapping("/clanok/{postId}")
    public String viewPostPage(@PathVariable int postId, Model model) {
        Optional<Post> post = postService.getPostById(postId);

        if (post.isPresent() && post.get().isActivePost()) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            boolean isReader= authentication.getAuthorities().stream().anyMatch(auth -> auth.getAuthority().equals("reader"));

            if(isReader) {
                post.get().setViews(post.get().getViews() + 1);
                postService.savePost(post.get());

                CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
                int userId = (int) userDetails.getId();
                Like likeDetails = likeService.getLikeByPostAndUser(postId, userId);
                boolean hasCommented = commentService.hasCommented(userId, postId);
                model.addAttribute("hasCommented", hasCommented);
                System.out.println(hasCommented);
                if(likeDetails != null) {
                    model.addAttribute("likeDetails", likeDetails);
                }
            }

            List<Post> recommendedPosts = postService.getRecommendedPosts(post.get().getCategory().getId(), post.get().getId());

            Collections.reverse(post.get().getComments());
            model.addAttribute("post", post.get());

            int likeCount = (int) post.get().getLikes().stream()
                    .filter(like -> "like".equalsIgnoreCase(like.getLikeType()))
                    .count();
            int dislikeCount = (int) post.get().getLikes().stream()
                    .filter(like -> "dislike".equalsIgnoreCase(like.getLikeType()))
                    .count();

            model.addAttribute("recommendedPosts", recommendedPosts);
            model.addAttribute("likeCount", likeCount);
            model.addAttribute("dislikeCount", dislikeCount);
            model.addAttribute("like", new Like());
        } else{
            return "error/not-active-post";
        }

        model.addAttribute("activePage", "index");
        return "pages/post";
    }

    @PostMapping("/hodnotenie/pridat")
    public String saveComment(@RequestParam int postId, @RequestParam String text, Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        int userId = userDetails.getId();

        Post post = postService.getPostById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        User user = userService.getUserById(userId).orElseThrow(() -> new RuntimeException("User not found"));


        Comment comment = new Comment();
        comment.setPost(post);
        comment.setUser(user);
        comment.setComment(text);
        comment.setCreated_at(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));

        post.setViews(post.getViews() - 1);
        postService.savePost(post);

        commentService.addComment(comment);
        return "redirect:/clanok/" + postId + "#hodnotenie";
    }

    @PostMapping("/hodnotenie/upravit")
    public String updateComment(@RequestParam int commentId, @RequestParam String text, Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        int userId = userDetails.getId();

        Comment comment = commentService.getComment(commentId);

        if (comment.getUser().getId() != userId) {
            throw new RuntimeException("Unauthorized to edit this comment");
        }

        Post post = postService.getPostById(comment.getPost().getId()).orElseThrow(() -> new RuntimeException("Post not found"));
        post.setViews(post.getViews() - 1);
        postService.savePost(post);

        comment.setComment(text);
        commentService.addComment(comment);
        return "redirect:/clanok/" + comment.getPost().getId() + "#hodnotenie";
    }

    @PostMapping("/hodnotenie/vymazat")
    public String deleteComment(@RequestParam int commentId, Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        int userId = userDetails.getId();

        Comment comment = commentService.getComment(commentId);

        if (comment.getUser().getId() != userId) {
            throw new RuntimeException("Unauthorized to delete this comment");
        }

        Post post = postService.getPostById(comment.getPost().getId()).orElseThrow(() -> new RuntimeException("Post not found"));
        post.setViews(post.getViews() - 1);
        postService.savePost(post);

        commentService.deleteComment(commentId);

        return "redirect:/clanok/" + post.getId() + "#hodnotenie";
    }

    @PostMapping("/hodnotenie/ban")
    public String banComment(@RequestParam int commentId, Authentication authentication){
        Comment comment = commentService.getComment(commentId);
        comment.setBanned(true);
        commentService.addComment(comment);
        return "redirect:/clanok/" + comment.getPost().getId() + "#hodnotenie";
    }

    @PostMapping("/pridat/like")
    public String saveLike(@RequestParam("post_id") int postId, @RequestParam("like_type") String likeType, Authentication authentication, RedirectAttributes redirectAttributes) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        System.out.println(userDetails.getRole());
        int userId = userDetails.getId();
        Post post = postService.getPostById(postId).orElseThrow(() -> new RuntimeException("Post not found"));

        if(userDetails.getRole().equals("author") || userDetails.getRole().equals("admin")){
            redirectAttributes.addFlashAttribute("likeMessage", "Admin a autor nemôžu hodnotiť články!");
            return "redirect:/clanok/" + post.getId();
        }

        post.setViews(post.getViews() - 1);
        postService.savePost(post);
        Like likeDetails=likeService.getLikeByPostAndUser(postId, userId);
        if(likeDetails == null) { //ked pouzivatel este nehodnotil clanok
            Like like = new Like();

            like.setPost(post);
            like.setUser(userService.getUserById(userId).orElseThrow(() -> new RuntimeException("User not found")));
            like.setLikeType(likeType);
            like.setLikedAt(LocalDateTime.now());

            likeService.addLike(like);
            redirectAttributes.addFlashAttribute("likeMessage", "Vaše hodnotenie ("+likeType + "), sme úspešne zaznamenali!");
        } else{
            if (likeDetails.getLikeType().equals(likeType)) {
                likeService.deleteLike(likeDetails.getId());
                redirectAttributes.addFlashAttribute("likeMessage", "Vaše hodnotenie (" + likeType + ") sme úspešne odstránili!");
            } else {
                likeDetails.setLikeType(likeType);
                likeService.addLike(likeDetails);
                redirectAttributes.addFlashAttribute("likeMessage", "Vaše hodnotenie sme zmenili na " + likeType + ".");
            }
        }

        return "redirect:/clanok/" + post.getId();
    }

    //profile
    @GetMapping("/autor/{id}")
    public String showAuthorPage(@PathVariable int id, Model model) {
        User author = userService.getUserById(id).orElseThrow(() -> new RuntimeException("User not found"));

        if(author.getRole().equals("author")){
            List<Post> posts = postService.getActivePostsByAuthorId(author.getId());
            int followers = followerService.countUsersFollowingAuthor(author.getId());
            model.addAttribute("publications", posts.size());
            model.addAttribute("posts", posts);
            model.addAttribute("author", author);
            model.addAttribute("followers", followers);

            //pouzivatel uz sleduje?
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            int userId = (int) userDetails.getId();
            boolean followed = followerService.existsByUserIdAndAuthorId(userId, author.getId());
            model.addAttribute("following", followed);

            return "pages/author-profile";
        } else{
            return "error";
        }
    }

    //sledovanie
    @PostMapping("/autor/sledovat")
    public String followAuthor(@RequestParam int authorId, RedirectAttributes redirectAttributes) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        int userId = (int) userDetails.getId();

        User author = userService.getUserById(authorId).orElseThrow(() -> new RuntimeException("User not found"));
        boolean followed = followerService.existsByUserIdAndAuthorId(userId, author.getId());
        if(followed){
            followerService.unfollowAuthor(userId, author.getId());
            redirectAttributes.addFlashAttribute("followingMessage", "Tohto autora už nesledujete.");
        } else{
            Follower follower = new Follower();
            follower.setUser(userService.getUserById(userId).orElseThrow(() -> new RuntimeException("User not found")));
            follower.setFollowingUser(author);
            follower.setFollowedAt(LocalDateTime.now());
            followerService.save(follower);
            redirectAttributes.addFlashAttribute("followingMessage", "Začali ste sledovať autora.");
        }

        return "redirect:/autor/" + authorId;
    }


}
