package webchat.libmanagementproject.entities;

import webchat.libmanagementproject.enums.REQUEST_STATUS;

import java.time.LocalDate;
import java.util.UUID;

public class BookRequestInfo {
    private UUID user_id;
    private UUID request_id;
    private UUID book_id;
    private String book_title;
    private String book_author;
    private REQUEST_STATUS status;
    private LocalDate borrow_date;
    private LocalDate return_date;

    public BookRequestInfo(UUID user_id,UUID request_id, UUID book_id, String bookTitle, String bookAuthor, REQUEST_STATUS status, LocalDate borrow_date, LocalDate deadline) {
        this.user_id = user_id;
        this.request_id = request_id;
        this.book_id = book_id;
        this.book_title = bookTitle;
        this.book_author = bookAuthor;
        this.status = status;
        this.borrow_date = borrow_date;
        this.return_date = deadline;
    }

    public void setUser_id(UUID user_id) {
        this.user_id = user_id;
    }
    public void setBook_id(UUID book_id) {
        this.book_id = book_id;
    }

    public UUID getRequest_id() {
        return request_id;
    }
    public void setRequest_id(UUID request_id) {
        this.request_id = request_id;
    }

    public String getBook_title() {
        return book_title;
    }
    public void setBook_title(String book_title) {
        this.book_title = book_title;
    }

    public String getBook_author() {
        return book_author;
    }
    public void setBook_author(String book_author) {
        this.book_author = book_author;
    }

    public REQUEST_STATUS getStatus() {
        return status;
    }
    public void setStatus(REQUEST_STATUS status) {
        this.status = status;
    }

    public LocalDate getBorrow_date() {
        return borrow_date;
    }
    public void setBorrow_date(LocalDate borrow_date) {
        this.borrow_date = borrow_date;
    }

    public LocalDate getReturn_date() {
        return return_date;
    }
    public void setReturn_date(LocalDate return_date) {
        this.return_date = return_date;
    }

    public UUID getBook_id() {
        return book_id;
    }

    public UUID getUser_id() {
        return user_id;
    }
}
