package webchat.libmanagementproject.entities;

import jakarta.persistence.*;
import webchat.libmanagementproject.enums.REQUEST_STATUS;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "books_request")
public class BookRequest {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "BINARY(16)", nullable = false)
    private UUID requestId;

    @Column(name="user_id", columnDefinition = "BINARY(16)", nullable = false)
    private UUID userId;

    @Column(name = "book_id" , columnDefinition = "BINARY(16)", nullable = false)
    private UUID bookId;

    private LocalDate rqdate = LocalDate.now();

    private LocalDate dldate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private REQUEST_STATUS status = REQUEST_STATUS.PENDING; //Default enum value

    @Transient
    private BookInfo book;

    public BookRequest() {
    }

    public UUID getRequestId() {
        return requestId;
    }
    public void setRequestId(UUID requestId) {
        this.requestId = requestId;
    }

    public void setStatus(REQUEST_STATUS status) {
        this.status = status;
    }
    public REQUEST_STATUS getStatus() {
        return status;
    }
    public void setRequestDate(LocalDate request_date) {
        this.rqdate = request_date;
    }
    public LocalDate getRequestDate() {
        return this.rqdate;
    }
    public void setDeadlineDate(LocalDate deadline_date) {
        this.dldate = deadline_date;
    }
    public LocalDate getDeadlineDate() {
        return this.dldate;
    }
    public UUID getBookRequestId(){
        return requestId;
    }
    public void setBookRequestId(UUID request_id){
        this.requestId = request_id;
    }
    public UUID getUserId() {
        return userId;
    }
    public void setUserId(UUID user_id) {
        this.userId = user_id;
    }
    public UUID getBookId() {
        return bookId;
    }
    public void setBookId(UUID book_id) {
        this.bookId = book_id;
    }
}
