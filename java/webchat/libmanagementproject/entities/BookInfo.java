package webchat.libmanagementproject.entities;

import jakarta.persistence.*;
import webchat.libmanagementproject.enums.BOOK_STATUS;

import java.util.Set;
import java.util.UUID;

/**
 * Info class for storing book details
 */
@Entity
@Table(name = "books_info")
public class BookInfo {

    private String isbn;

    /**
     * Auto-generates unique UUID for database with default constructor ()
     * User doesn't manually input BookInfo's id but JPA manages and checks if a new UUID is available
     */
    @Id
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "publication_year")
    private String published_date;

    public String title;

    private String author;

    private String publisher;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String page_count;

    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BOOK_STATUS status = BOOK_STATUS.AVAILABLE;

    private String image_url;

    public BookInfo() {}

    public BookInfo(String isbn, String title, String date, String author, String publisher, String description, String category, String pageCount, String image) {
        this.isbn = isbn;
        this.title = title;
        this.published_date = date;
        this.author = author;
        this.publisher = publisher;
        this.description = description;
        this.category = category;
        this.image_url = image;
    }
    //

    @ManyToMany(mappedBy = "favoriteBooks")
    private Set<UserContext> favoritedByUsers;

    // Getters and Setters

    public String getImage_url() {
        return image_url;
    }
    public void setImage_url(String image_url) {
        this.image_url = image_url;
    }


    public BOOK_STATUS getStatus() {
        return status;
    }
    public void setStatus(BOOK_STATUS status) {
        this.status = status;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getPublished_date() {
        return published_date;
    }

    public void setPublished_date(String published_date) {
        this.published_date = published_date;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPage_count() {
        return page_count;
    }

    public void setPage_count(String page_count) {
        this.page_count = page_count;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
