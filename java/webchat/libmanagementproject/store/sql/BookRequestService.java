package webchat.libmanagementproject.store.sql;

import org.springframework.stereotype.Service;
import webchat.libmanagementproject.entities.BookRequest;
import webchat.libmanagementproject.enums.REQUEST_STATUS;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookRequestService {

    private final BookRequestRepository bookRequestRepository;

    public BookRequestService(BookRequestRepository bookRequestRepository) {
        this.bookRequestRepository = bookRequestRepository;
    }

    //----------------------------------------------------------------------------------------------

    /**
     * Make a new book-request with given UUIDs.
     * @param userId
     * @param bookId
     * @return
     */
    public BookRequest createRequest(UUID userId, UUID bookId) {
        // Check if a pending request already exists
        Optional<BookRequest> existing = bookRequestRepository.findByBookIdAndUserIdAndStatus(userId, bookId, REQUEST_STATUS.PENDING);
        if (existing.isEmpty()) {
            BookRequest request = new BookRequest();
            request.setBookId(bookId);
            request.setUserId(userId);
            request.setStatus(REQUEST_STATUS.PENDING);
            request.setRequestDate(LocalDate.now());
            //Automatically sets deadline to 2 months from borrow date
            request.setDeadlineDate(LocalDate.now().plusMonths(2));
            return bookRequestRepository.save(request);
        }
        else{
            return existing.get();
        }
    }
    public void deleteRequestById(UUID requestId) {
        bookRequestRepository.deleteById(requestId);
    }


    public BookRequest getRequestById(UUID requestId) {
        return bookRequestRepository.findById(requestId).orElse(null);
    }


    public List<BookRequest> getCurrentBorrowingsForUser(UUID userId) {
        Optional<List<BookRequest>> book_requests = bookRequestRepository.findAllByUserId(userId);
        return book_requests.orElseGet(ArrayList::new);
    }

    public long getPendingCount(){
        return bookRequestRepository.countByStatus(REQUEST_STATUS.PENDING);
    }

    public long getOverdueCount(){
        return bookRequestRepository.countByDldateBeforeAndStatus(LocalDate.now(), REQUEST_STATUS.ACCEPTED);
    }

    // Display book requests
    public List<BookRequest> getRequestList(){
        return bookRequestRepository.findAll();
    }
    public List<BookRequest> getPendingRequestList(){
        return bookRequestRepository.findByStatus(REQUEST_STATUS.PENDING);
    }
    public List<BookRequest> getOverdueRequestList(){
        return bookRequestRepository.findByDldateBeforeAndStatus(LocalDate.now(), REQUEST_STATUS.ACCEPTED);
    }
    public  List<BookRequest> getAcceptedRequestList(){
        return bookRequestRepository.findByStatus(REQUEST_STATUS.ACCEPTED);
    }
    public List<BookRequest> getDeniedRequestList(){
        return bookRequestRepository.findByStatus(REQUEST_STATUS.DENIED);
    }
    public List<BookRequest> getReturnedRequestList() {
        return bookRequestRepository.findByStatus(REQUEST_STATUS.RETURN);
    }
    //Get book requests based on filters
    public List<BookRequest> getFilteredRequestList(REQUEST_STATUS status){
        return bookRequestRepository.findByStatus(status);
    }

    public void updateStatus(UUID requestId, REQUEST_STATUS status) {
        bookRequestRepository.updateBookRequestByRequestId(requestId, status);
    }
    public void deleteRequest(UUID requestId) {
        bookRequestRepository.deleteByRequestId(requestId);
    }

    public Optional<List<BookRequest>> getRequestByUserId(UUID userId) {
        return bookRequestRepository.findAllByUserId(userId);
    }

    public Optional<List<BookRequest>> getRequestByBookId(UUID id) {
        return bookRequestRepository.findAllByBookId(id);
    }

    public Optional<List<BookRequest>> getRequestByRequestId(UUID id) {
        return bookRequestRepository.findByRequestId(id);
    }

    public long getBorrowCountById(UUID id) {
        return bookRequestRepository.countByStatusAndUserId(REQUEST_STATUS.ACCEPTED, id);
    }

    public long getPendingCountById(UUID id) {
        return bookRequestRepository.countByStatusAndUserId(REQUEST_STATUS.PENDING, id);
    }

    public long getOverdueCountById(UUID id) {
        return bookRequestRepository.countByDldateBeforeAndStatusAndUserId(LocalDate.now(), REQUEST_STATUS.ACCEPTED, id);
    }
}
