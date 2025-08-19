package webchat.libmanagementproject.store.sql;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import webchat.libmanagementproject.entities.BookRequest;
import webchat.libmanagementproject.enums.REQUEST_STATUS;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookRequestRepository extends JpaRepository<BookRequest, UUID> {

    Optional<BookRequest> findByBookIdAndUserIdAndStatus(UUID userId, UUID bookId, REQUEST_STATUS status);

    Optional<List<BookRequest>> findAllByUserId(UUID userId);
    Optional<List<BookRequest>> findAllByBookId(UUID id);
    Optional<List<BookRequest>> findByRequestId(UUID id);

    void deleteByRequestId(UUID requestId);

    @Modifying
    @Transactional
    @Query("UPDATE BookRequest br SET br.status = :status WHERE br.requestId = :requestId")
    void updateBookRequestByRequestId(@Param("requestId") UUID requestId,
                                      @Param("status") REQUEST_STATUS status);


    //Count for each type of status for a book request
    Long countByStatus(REQUEST_STATUS status);

    //ADMIN
    //Get the count for books that are past due date as of LocalDate.now() with the status
    Long countByDldateBeforeAndStatus(LocalDate today, REQUEST_STATUS status);
    //Get all book requests that are past due date
    List<BookRequest> findByStatus(REQUEST_STATUS status);
    List<BookRequest> findByDldateBeforeAndStatus(LocalDate now, REQUEST_STATUS requestStatus);

    //USERS
    Long countByStatusAndUserId(REQUEST_STATUS status, UUID userId);
    Long countByDldateBeforeAndStatusAndUserId(LocalDate today, REQUEST_STATUS status, UUID id);
}
