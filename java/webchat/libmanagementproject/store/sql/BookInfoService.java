package webchat.libmanagementproject.store.sql;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import webchat.libmanagementproject.entities.BookInfo;
import webchat.libmanagementproject.enums.BOOK_STATUS;

import java.util.UUID;

/**
 *  Service class for book retrieval, interaction with db and search API with GoogleBooks
 *  Use pre-built methods from the SQLSchema interface JPA SQL db connector
 *  Use middleware services from the inner SQLSchema interface, managed by SpringBoot @Service
 */
@Service
public class BookInfoService {

    private final BookInfoRepository bookInfoRepository;

    public BookInfoService(BookInfoRepository repository) {
        this.bookInfoRepository = repository;
    }

//-----------------------------------------------------------------------------------------------------------

    /**
     * Returns random UUID
     */

    public boolean isIdExist(UUID uuid) {
        return bookInfoRepository.existsById(uuid);
    }
    public boolean isIsbnExist(String isbn) {
        return bookInfoRepository.existsByIsbn(isbn);
    }

//-----------------------------------------------------------------------------------------------------------

    /**
     * Create a BookInfo entry in the books_info table in SQL db
     * Annotate @Transactional means either all functions work successfully or rollback
     *
     * @return
     */
    public BookInfo createBookEntry(BookInfo book) {
        System.out.println("GOT HERE");
        //If isbn_10 already matching in db, no need to create a new entry
        if(!isIsbnExist(book.getIsbn())) {
            System.out.println("HERE");
            UUID id = UUID.randomUUID() ;
            while(isIdExist(id)) id = UUID.randomUUID();
            book.setId(id);
            bookInfoRepository.save(book);
        }
        else{
            System.out.println("REACHED");
            bookInfoRepository.save(book);
        }
        return book;
    }


    /**
     * Delete a BookInfo entry in the books_info table with matching signature ID in the SQL db.
     * If no ID matches, silently fails.
     */
    public boolean removeBookEntry(UUID book_id) {
        bookInfoRepository.deleteById(book_id);
        return !isIdExist(book_id);
    }


    //-----------------------------------------------------------------------------------------------------------

    /**
     * Pagination stuff
     */
    public Page<BookInfo> findAll(Pageable pageable) {
        return bookInfoRepository.findAll(pageable);
    }


    public Page<BookInfo> searchPaged(String query, Pageable pageable) {
        return bookInfoRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query, pageable);
    }

    public BookInfo getBookById(UUID bookId) {
        return bookInfoRepository.findById(bookId).orElse(null);
    }


    //Stats
    public long getBorrowCount(){
        return bookInfoRepository.countByStatus(BOOK_STATUS.BORROWED);
    }

    public void updateStatus(UUID bookId, BOOK_STATUS status) {
        bookInfoRepository.updateBookInfoStatusByBookId(bookId , status);
    }

}