package sk.ukf.blogovaciaplatforma.form;

import jakarta.validation.constraints.*;

import java.util.List;

public class PostForm {
    private Integer id;

    @NotBlank(message = "Názov nemôže byť prázdny.")
    @Size(min=5, max = 255, message = "Názov musí mať menej ako 255 znakov a viac ako 5.")
    private String postTitle;

    @NotBlank(message = "Krátky popis nemôže byť prázdny.")
    @Size(min=8, max = 255, message = "Krátky popis musí mať menej ako 255 znakov a viac ako 8.")
    private String shortDescription;

    @NotBlank(message = "Odkaz na obrazok nemôže byť prázdny.")
    @Size(min=10, max = 255, message = "Odkaz musi mat menej ako 255 znakov a viac ako 10.")
    private String previewImagePath;
    private String postContent;

    @NotNull(message = "Kategória nemôže byť prázdne.")
    private Integer categoryId;

    private String tagIds; //javascript posle ako string a potom bude split a konvertovane na list

    @NotNull(message = "Čas na čítanie musí byť zadaný.")
    @Min(value = 1, message = "Čas na čítanie musí byť aspoň 1 minúta.")
    @Max(value = 1440, message = "Čas na čítanie musí byť maximálne 50 minút.")
    private Integer timeToRead;

    @NotBlank(message = "Technická úroveň nemôže byť prázdna.")
    private String techLevel;
    private String githubRepository;
    private Boolean activePost;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Boolean isActivePost() {
        return activePost;
    }

    public Boolean getActivePost() {
        return activePost;
    }

    public void setActivePost(Boolean activePost) {
        this.activePost = activePost;
    }

    public String getGithubRepository() {
        return githubRepository;
    }

    public void setGithubRepository(String githubRepository) {
        this.githubRepository = githubRepository;
    }

    public String getTechLevel() {
        return techLevel;
    }

    public void setTechLevel(String techLevel) {
        this.techLevel = techLevel;
    }

    public Integer getTimeToRead() {
        return timeToRead;
    }

    public void setTimeToRead(Integer timeToRead) {
        this.timeToRead = timeToRead;
    }

    public String getTagIds() {
        return tagIds;
    }

    public void setTagIds(String tagIds) {
        this.tagIds = tagIds;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getPostContent() {
        return postContent;
    }

    public void setPostContent(String postContent) {
        this.postContent = postContent;
    }

    public String getPreviewImagePath() {
        return previewImagePath;
    }

    public void setPreviewImagePath(String previewImagePath) {
        this.previewImagePath = previewImagePath;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public void setPostTitle(String postTitle) {
        this.postTitle = postTitle;
    }


}
