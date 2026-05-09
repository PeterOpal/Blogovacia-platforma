package sk.ukf.blogovaciaplatforma.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.blogovaciaplatforma.config.CustomUserDetails;
import sk.ukf.blogovaciaplatforma.entity.*;
import sk.ukf.blogovaciaplatforma.form.ChangePassword;
import sk.ukf.blogovaciaplatforma.form.PostForm;
import sk.ukf.blogovaciaplatforma.service.*;
import sk.ukf.blogovaciaplatforma.validation.PasswordValidation;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/profil")
public class DashboardController {

    @Autowired
    private PostService postService;

    @Autowired
    private TagService tagService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private FollowerService followerService;

    @Autowired
    private ProfilePictureService profilePictureService;

    @GetMapping("/moj-profil")
    public String dashboard(Model model, Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String role = userDetails.getRole();
        Optional<User> user = userService.getUserById(userDetails.getId());

        if(user.isPresent()){
            model.addAttribute("user", user.get());
            switch (role) {
                case "admin": {
                    return "dashboard/admin";
                }
                case "author": {
                    List<Post> activePosts = postService.getActivePostsByAuthorId(userDetails.getId());
                    model.addAttribute("posts", activePosts);

                    List<User> followers = followerService.getReadersFollowingAuthor(userDetails.getId());
                    model.addAttribute("followers", followers);

                    return "dashboard/author";
                }
                case "reader": {
                    List<Comment> readerComments = commentService.getCommentsByReaderId(userDetails.getId());
                    model.addAttribute("readerComments", readerComments);

                    List<User> followingAuthors = followerService.getAuthorsFollowedByUser(userDetails.getId());
                    model.addAttribute("authors", followingAuthors);
                    System.out.println(followingAuthors.size());
                    model.addAttribute("followingAuthorsSize", followingAuthors.size());
                    return "dashboard/reader";
                }
                default: return "error";
            }
        }

        return "error";
    }

    //PRE authors
    @GetMapping("/moje-clanky")
    public String showPostList(Authentication authentication, Model model) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        int authorId = (int) userDetails.getId();
        List<Post> posts = postService.getPostsByAuthorId(authorId);
        Collections.reverse(posts);
        model.addAttribute("posts", posts);
        return "dashboard/author/post-list";
    }

    @GetMapping("/vytvorit-clanok")
    public String createNewPost(Authentication authentication, Model model) {
        model.addAttribute("tags", tagService.getAllTags());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("post", new PostForm());

        return "dashboard/author/create-post";
    }

    @PostMapping("/upravit-clanok/{id}")
    public String updatePost(@PathVariable int id, Model model) {
        Optional<Post> existingPost = postService.getPostById(id);
        PostForm postForm = new PostForm();

        if (existingPost.isPresent()) {
            System.out.println(existingPost.get().getId());
            postForm.setId(existingPost.get().getId());
            postForm.setPostTitle(existingPost.get().getPostTitle());
            postForm.setShortDescription(existingPost.get().getShortDescription());
            postForm.setPreviewImagePath(existingPost.get().getPreviewImagePath());
            postForm.setPostContent(existingPost.get().getPostContent());
            postForm.setCategoryId(existingPost.get().getCategory().getId());
            postForm.setTagIds(existingPost.get().getTags().stream()
                    .map(tag -> String.valueOf(tag.getId()))
                    .collect(Collectors.joining(",")));
            postForm.setTimeToRead(existingPost.get().getTimeToRead());
            postForm.setTechLevel(existingPost.get().getTechLevel());
            postForm.setGithubRepository(existingPost.get().getGithubRepository());
            postForm.setActivePost(existingPost.get().getActivePost());
        }

        model.addAttribute("tags", tagService.getAllTags());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("post", postForm);
        return "dashboard/author/create-post";
    }

    @PostMapping("/ulozit-clanok")
    public String saveNewPost(@ModelAttribute("post") @Valid PostForm postForm, BindingResult bindingResult, Authentication authentication, Model model) {

        if (bindingResult.hasErrors()) {
            List<Category> categories = categoryService.getAllCategories();
            List<Tag> tags = tagService.getAllTags();

            model.addAttribute("categories", categories);
            model.addAttribute("tags", tags);
            return "dashboard/author/create-post";
        }

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        int authorId = (int) userDetails.getId();

        Category category = categoryService.getCategoryById(postForm.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        User author = userService.getUserById(authorId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post;
        if (postForm.getId() != null) { //update
            post = postService.getPostById(postForm.getId()).orElseThrow(() -> new RuntimeException("Post not found"));
        } else { //create
            post = new Post();
            post.setAuthor(author);
        }
        if(!postForm.getTagIds().isEmpty()){
            List<Integer> tagIdList = Arrays.stream(postForm.getTagIds().split(","))
                    .map(Integer::parseInt)
                    .toList();
            List<Tag> tags = tagService.getTagsByIds(tagIdList);
            post.setTags(tags);
        }
        post.setPostTitle(postForm.getPostTitle());
        post.setPostContent(postForm.getPostContent());
        post.setActivePost(postForm.getActivePost());
        post.setGithubRepository(postForm.getGithubRepository());
        post.setPreviewImagePath(postForm.getPreviewImagePath());
        post.setShortDescription(postForm.getShortDescription());
        post.setTechLevel(postForm.getTechLevel());
        post.setAuthor(author);
        post.setCategory(category);
        post.setTimeToRead(postForm.getTimeToRead());
        post.setActivePost(postForm.getActivePost());

        System.out.println(postForm.getActivePost());
        postService.savePost(post);

        return "redirect:moje-clanky";
    }

    @PostMapping("/vymazat-clanok/{id}")
    public String deletePost(@PathVariable int id) {
        try {
            postService.deletePost(id);
        } catch (IllegalArgumentException e) {
        }
        return "redirect:/profil/moje-clanky";
    }

    //ADMIN
    @GetMapping("/administracia")
    public String showAdmin(Model model, Authentication authentication) {
        List<Category> categories = categoryService.getAllCategories();
        List<Tag> tags = tagService.getAllTags();
        List<User> users = userService.getAllUsers();

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        int id=userDetails.getId();

        Iterator<User> iterator = users.iterator();
        while (iterator.hasNext()) {
            User user = iterator.next();
            if (user.getId()==id) {
                iterator.remove();
            }
        }

        model.addAttribute("users", users);
        model.addAttribute("categories", categories);
        model.addAttribute("tags", tags);

        return "dashboard/admin/admin";
    }

    @PostMapping("/administracia/kategoria/aktualizovat")
    public String editCategory(@RequestParam int categoryId, @RequestParam String categoryName, @RequestParam String categoryDescription, RedirectAttributes redirectAttributes) {
        Optional<Category> category = categoryService.getCategoryById(categoryId);
        if (category.isPresent()) {
            category.get().setCategoryName(categoryName);
            category.get().setCategoryDescription(categoryDescription);

            categoryService.saveCategory(category.get());
            redirectAttributes.addFlashAttribute("categoryMessage", "Kategóriu (" + category.get().getCategoryName() + ") sme úspešne aktualizovali!");
        } else{
            redirectAttributes.addFlashAttribute("categoryMessage", "Nastala chyba pri aktualizácii.");
        }

        return "redirect:/profil/administracia#kategoria";
    }

    @PostMapping("/administracia/kategoria/pridat")
    public String addCategory(@RequestParam String categoryName, @RequestParam String categoryDescription, RedirectAttributes redirectAttributes){
        Category category = new Category();
        category.setCategoryName(categoryName);
        category.setCategoryDescription(categoryDescription);
        try{
            categoryService.saveCategory(category);
            redirectAttributes.addFlashAttribute("categoryMessage", "Úspešne sme uložili novú kategóriu: " + category.getCategoryName());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("categoryMessage", "Nastala chyba pri uložení.");
        }
        return "redirect:/profil/administracia#kategoria";
    }

    @PostMapping("/administracia/tag/aktualizovat")
    public String editTag(@RequestParam int tagId, @RequestParam String tagName, RedirectAttributes redirectAttributes) {
        Optional<Tag> tag = tagService.getTagById(tagId);
        if (tag.isPresent()) {
            tag.get().setName(tagName);
            tagService.saveTag(tag.get());
            redirectAttributes.addFlashAttribute("tagMessage", "Tag (" + tag.get().getName() + ") sme úspešne aktualizovali!");
        } else{
            redirectAttributes.addFlashAttribute("tagMessage", "Nastala chyba pri aktualizácii.");
        }
        return "redirect:/profil/administracia#tag";
    }

    @PostMapping("/administracia/tag/pridat")
    public String addTag(@RequestParam String tagName, RedirectAttributes redirectAttributes){
        Tag tag = new Tag();
        tag.setName(tagName);
        try{
            tagService.saveTag(tag);
            redirectAttributes.addFlashAttribute("tagMessage", "Úspešne sme uložili nový tag: " + tag.getName());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("tagMessage", "Nastala chyba pri uložení.");
        }
        return "redirect:/profil/administracia#tag";
    }

    @PostMapping("/administracia/kategoria/vymazat")
    public String removeCategory(@RequestParam int categoryId, RedirectAttributes redirectAttributes) {
        try {
            Optional<Category> categoryOptional = categoryService.getCategoryById(categoryId);
            if (categoryOptional.isEmpty()) {
                redirectAttributes.addFlashAttribute("categoryMessage", "Kategória nebola nájdená.");
                return "redirect:/profil/administracia#kategoria";
            }

            boolean hasConnectedPosts = postService.existsPostByCategoryId(categoryId);

            if (hasConnectedPosts) {
                redirectAttributes.addFlashAttribute("categoryMessage", "Kategóriu nie je možné vymazať, pretože má priradené príspevky.");
                return "redirect:/profil/administracia#kategoria";
            }

            categoryService.deleteCategoryById(categoryId);
            redirectAttributes.addFlashAttribute("categoryMessage", "Kategória bola úspešne vymazaná.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("categoryMessage", "Pri odstraňovaní kategórie došlo k chybe.");
        }

        return "redirect:/profil/administracia#kategoria";
    }

    @PostMapping("/administracia/tag/vymazat")
    public String removeTag(@RequestParam int tagId, RedirectAttributes redirectAttributes) {
        if (tagService.existsTagInPosts(tagId)) {
            redirectAttributes.addFlashAttribute("tagMessage", "Tag nie je možné vymazať, pretože je priradený k príspevkom.");
        } else{
            tagService.deleteTag(tagId);
            redirectAttributes.addFlashAttribute("tagMessage", "Tag bol úspešne vymazaný.");
        }

        return "redirect:/profil/administracia#tag";
    }

    @PostMapping("/administracia/role/aktualizovat")
    public String updateRole(@RequestParam int userId, @RequestParam String roleName, RedirectAttributes redirectAttributes) {
        Optional<User> user = userService.getUserById(userId);
        if (user.isPresent()) {
            if(user.get().getRole().equals(roleName)){
                redirectAttributes.addFlashAttribute("roleMessage", "Používateľ: " + user.get().getFirstName() + " " + user.get().getLastName() + " už má určitú rolu. (" + user.get().getRole() + ")");
            } else {
                user.get().setRole(roleName);
                userService.updateUser(user.get());
                redirectAttributes.addFlashAttribute("roleMessage", "Úspešne sme aktualizovali používateľa " + user.get().getFirstName() + " " + user.get().getLastName() + " na role " + roleName);
            }
        } else{
            redirectAttributes.addFlashAttribute("roleMessage", "Pri aktualizacii došlo k chybe.");
        }
        return "redirect:/profil/administracia#role";
    }

    @GetMapping("/nastavenia")
    public String showSettings(Model model, Authentication authentication){
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Optional<User> user = userService.getUserById(userDetails.getId());

        if(user.isPresent()){
            model.addAttribute("user", user.get());
        } else{
            return "error";
        }

        return "dashboard/settings";
    }

    @GetMapping("/nastavenia/aktualizacia")
    public String showUpdateSettingsForm(Model model, Authentication authentication){
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Optional<User> user = userService.getUserById(userDetails.getId());
        if(user.isPresent()){
            model.addAttribute("user", user.get());
        } else{
            return "error";
        }

        return "dashboard/settings-form";
    }

    @PostMapping("/nastavenia/ulozit")
    public String updateUserProfile(@ModelAttribute User user, @RequestParam("profilePictureInput") MultipartFile profilePicture, RedirectAttributes redirectAttributes, Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Optional<User> existingUser = userService.getUserById(userDetails.getId());

        if(existingUser.isPresent()){
            existingUser.get().setFirstName(user.getFirstName());
            existingUser.get().setLastName(user.getLastName());

            if(existingUser.get().getRole().equals("author")){
                existingUser.get().setBio(user.getBio());
                existingUser.get().setGithubProfile(user.getGithubProfile());
                existingUser.get().setSocialLink(user.getSocialLink());
            }

            try {
                if (!profilePicture.isEmpty()) {
                    String filePath = profilePictureService.saveProfilePicture(existingUser.get().getId(), profilePicture);
                    existingUser.get().setProfilePicturePath(filePath);
                }
                userService.updateUser(existingUser.get());
                redirectAttributes.addFlashAttribute("message", "Profil bol úspešne aktualizovaný. Ak ste aktualizovali obrázok, prosím, odhláste sa a znova sa prihláste!");
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("message", "Pri aktualizácii profilu došlo k chybe.");
            }
        } else{
            return "error";
        }

        return "redirect:/profil/nastavenia";
    }

    @GetMapping("/nastavenia/zmenit-heslo")
    public String changePasswordForm(Model model, Authentication authentication){
        model.addAttribute("password", new ChangePassword());
        return "dashboard/change-password-form";
    }

    @PostMapping("/nastavenia/ulozit-heslo")
    public String savePassword(@ModelAttribute("password") ChangePassword passwordDetails, RedirectAttributes redirectAttributes, Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Optional<User> user = userService.getUserById(userDetails.getId());

        if(user.isPresent()){
            PasswordValidation validatePassword = new PasswordValidation();
            String passwordCheck = validatePassword.isPasswordValid(passwordDetails.getNewPassword(), passwordDetails.getConfirmPassword());
            if(passwordCheck.equals("OK")){
                try {
                    userService.changePassword(user.get().getId(), passwordDetails.getCurrentPassword(), passwordDetails.getNewPassword(), passwordDetails.getConfirmPassword());
                    redirectAttributes.addFlashAttribute("message", "Heslo bolo úspešne zmenené!");
                } catch(Exception e) {
                    redirectAttributes.addFlashAttribute("message", "Chyba pri zmene hesla!");
                }
            } else{
                redirectAttributes.addFlashAttribute("message", passwordCheck);
            }
        } else{
            return "error";
        }

        return "redirect:/profil/nastavenia";
    }
}
