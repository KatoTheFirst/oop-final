package webchat.libmanagementproject.store.sql;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.util.annotation.NonNull;
import webchat.libmanagementproject.entities.BookInfo;
import webchat.libmanagementproject.enums.BOOK_STATUS;
import webchat.libmanagementproject.enums.REQUEST_STATUS;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookInfoRepository extends JpaRepository<BookInfo, UUID> {
    // Optional: Custom query methods (e.g., findByIsbn, etc.)


    /**
     * Book pagination
     * @param pageable
     * @return
     */
    Page<BookInfo> findAll(@NonNull Pageable pageable);


    //
    /**
     * Check if a random UUID is available
     * Check if an ISBN already exists
     * @param book_id
     * @return
     */
    boolean existsById(@NonNull UUID book_id);

    boolean existsByIsbn(String isbn);

    @Modifying
    @Transactional
    @Query("UPDATE BookInfo b SET b.status = :title WHERE b.id = :bookId")
    void updateBookInfoStatusByBookId(@Param("bookId") UUID bookId,
                                     @Param("title") BOOK_STATUS status);
    //-----------------------------------------------------------------------------------------------------------

    void deleteById(@NonNull UUID book_id);

    //-----------------------------------------------------------------------------------------------------------

    public Long countByStatus(BOOK_STATUS status);


    //-----------------------------------------------------------------------------------------------------------
    /**
     * Matches with case-sensitive for db query parameters.
     * Finds BookInfo entries with matching author strings
     * findBy${param} --> param MUST be identical to the field of BookInfo for case-sensitive
     */

    List<BookInfo> findByAuthor(String author);
    List<BookInfo> findByTitle(String title);
    List<BookInfo> findByAuthorAndTitle(String author, String title);

    List<BookInfo> findTop20ByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author);

    Page<BookInfo> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author, Pageable pageable);

}
