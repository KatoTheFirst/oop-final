package webchat.libmanagementproject.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import webchat.libmanagementproject.entities.BookInfo;
import webchat.libmanagementproject.entities.BookRequest;
import webchat.libmanagementproject.entities.BookRequestInfo;
import webchat.libmanagementproject.entities.UserContext;
import webchat.libmanagementproject.enums.BOOK_STATUS;
import webchat.libmanagementproject.enums.REQUEST_STATUS;
import webchat.libmanagementproject.store.sql.BookFetchAPI;
import webchat.libmanagementproject.store.sql.BookInfoService;
import webchat.libmanagementproject.store.sql.BookRequestService;
import webchat.libmanagementproject.store.sql.UserDataAcessService;

import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private BookInfoService bookInfoService;

    @Autowired
    private BookRequestService bookRequestService;

    @Autowired
    private UserDataAcessService userDataAcessService;

    @Autowired
    private UserContext userContext;

    // Serve the HTML view with data
    @GetMapping("/reload-content")
    public String reloadContent(@RequestParam (value="search", required = false) String search,
                                @RequestParam (value = "filter", required = false) String filter ,
                                @RequestParam (value = "queries", required = false) List<String> queries,
                                Model model) {

        adminDashboard(0,20,model);

        loadBookSearch(search,0 , 20, model);

        updateStats(model);

        updateRequests(filter, queries, model);

        return "admin";
    }

    private void adminDashboard(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        Page<BookInfo> bookPage = bookInfoService.findAll(pageable);

        if (page >= bookPage.getTotalPages()) {
            pageable = PageRequest.of(0, size, Sort.by("title").ascending());
            bookPage = bookInfoService.findAll(pageable);
            page = 0;
        }

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());
    }

    // Gets stats
    // Call GET request javascript to endpoint.
    private void updateStats(
            Model model
    ){
        long userCount = userDataAcessService.getUserCount();
        long borrowedCount = bookInfoService.getBorrowCount();
        long pendingRequests =  bookRequestService.getPendingCount();
        long overdueCount = bookRequestService.getOverdueCount();

        Map<String, Object> stats = new HashMap<>();
        stats.put("user_num", Long.toString(userCount));
        stats.put("borrow_num", Long.toString(borrowedCount));
        stats.put("pendingRequest_num", Long.toString(pendingRequests));
        stats.put("overdueCount_num", Long.toString(overdueCount));

        model.addAttribute("stats", stats);
    }

    private void updateRequests(
            String filter,
            List<String> queries,
            Model model
    ){
        List<BookRequest> requests = new ArrayList<>();

        if (queries != null && !queries.isEmpty()) {
            // A search query was provided.
            String request_type = queries.get(0);

            // Add a null check for queries.get(1) before attempting to use it
            if (queries.size() > 1 && queries.get(1) != null) {
                String uuidString = queries.get(1);

                try {
                    UUID id = UUID.fromString(uuidString);
                    System.out.println(id.toString() + " " + request_type);

                    // Use the request type to fetch the specific list of requests.
                    switch (request_type) {
                        case "userId" -> requests.addAll(bookRequestService.getRequestByUserId(id).orElse(new ArrayList<>()));
                        case "bookId" -> requests.addAll(bookRequestService.getRequestByBookId(id).orElse(new ArrayList<>()));
                        case "requestId" -> requests.addAll(bookRequestService.getRequestByRequestId(id).orElse(new ArrayList<>()));
                    }
                } catch (IllegalArgumentException e) {
                    System.err.println("Invalid UUID format provided: " + uuidString);
                    model.addAttribute("errorMessage", "Invalid ID format. Please use a valid UUID.");
                }
            }
        } else if (filter != null) { // The crucial null check for 'filter' is added here
            // No search query was provided, so use the status filter.
            switch (filter) {
                case "OVERDUE" -> requests.addAll(bookRequestService.getOverdueRequestList());
                case "PENDING" -> requests.addAll(bookRequestService.getPendingRequestList());
                case "ACCEPTED" -> requests.addAll(bookRequestService.getAcceptedRequestList());
                case "DENIED" -> requests.addAll(bookRequestService.getDeniedRequestList());
                case "RETURN" -> requests.addAll(bookRequestService.getReturnedRequestList());
                case "ALL" -> requests.addAll(bookRequestService.getRequestList());
            }
        } else {
            // Fallback for when both queries and filter are null
            requests.addAll(bookRequestService.getRequestList());
        }

        List<BookRequestInfo> infos = new ArrayList<>();
        if(!requests.isEmpty()){
            for(BookRequest request : requests){
                BookInfo book = bookInfoService.getBookById(request.getBookId());
                if(book != null){
                    infos.add(new BookRequestInfo(
                            request.getUserId(),
                            request.getRequestId(),
                            request.getBookId(),
                            book.getTitle(),
                            book.getAuthor(),
                            request.getStatus(),
                            request.getRequestDate(),
                            request.getDeadlineDate()
                    ));
                }
            }
        }
        model.addAttribute("requests", infos);
    }

    private void loadBookSearch(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        Page<BookInfo> bookPage;

        if (search != null && !search.isBlank()) {
            bookPage = bookInfoService.searchPaged(search, pageable);
            model.addAttribute("search", search);
        } else {
            bookPage = bookInfoService.findAll(pageable);
        }

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());

    }



    @GetMapping("/search")
    public String userSearch(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        Page<BookInfo> bookPage = bookInfoService.searchPaged(query, pageable);

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("search", query);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());

        return "redirect:/admin/reload-content?search=" + query;
    }

    // Save book
    @PostMapping(value = "/save-book", consumes = "application/json", produces = "application/json")
    @ResponseBody
    public BookInfo saveBook(@RequestBody BookInfo bookInfo) {
        if (bookInfo != null) {
            return bookInfoService.createBookEntry(bookInfo);
        }
        throw new IllegalArgumentException("BookInfo is null");
    }


    //Delete book (from book modify modal)
    @PostMapping("/delete-book")
    @ResponseBody
    public ResponseEntity<String> deleteBook(@RequestBody Map<String, UUID> payload) {
        UUID id = payload.get("id");
        boolean deleted = false;
        if(id != null) {
            deleted = bookInfoService.removeBookEntry(id);
        }
        if (deleted) {
            return ResponseEntity.ok("Book deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Book not found");
        }
    }

    // Fetch book (returns JSON if called via AJAX)
    @GetMapping(value = "/fetch-book", produces = "application/json")
    @ResponseBody
    public BookInfo fetchBook(@RequestParam String isbn_10) throws Exception {
        BookInfo book = BookFetchAPI.getBookInfo(isbn_10);
        if (book != null) {
            return book;
        }
        throw new IllegalArgumentException("No book found for ISBN " + isbn_10);
    }

    @PostMapping("/edit-book")
    @ResponseBody
    public BookInfo updateBook(@RequestBody BookInfo updatedBook) {
        // Assuming your service layer has an update method
        return bookInfoService.createBookEntry(updatedBook);
    }


    @PostMapping("/confirm-request")
    @ResponseBody
    public ResponseEntity<String> confirmRequest(@RequestBody Map<String, String> payload) {
        UUID requestId = UUID.fromString(payload.get("requestId"));
        UUID bookId = UUID.fromString(payload.get("bookId"));

        // 1. Update book_request table → status = ACCEPTED
        bookRequestService.updateStatus(requestId, REQUEST_STATUS.ACCEPTED);

        // 2. Update book_info table → status = BORROWED
        bookInfoService.updateStatus(bookId,BOOK_STATUS.BORROWED);

        return ResponseEntity.ok("Success");
    }

    @PostMapping("/return-request")
    @ResponseBody
    public ResponseEntity<String> returnRequest(@RequestBody Map<String, String> payload) {
        UUID requestId = UUID.fromString(payload.get("requestId"));
        UUID bookId = UUID.fromString(payload.get("bookId"));

        // 1. Update book_request → status = RETURNED
        bookRequestService.updateStatus(requestId, REQUEST_STATUS.RETURN);

        // 2. Update book_info → status = AVAILABLE
        bookInfoService.updateStatus(bookId, BOOK_STATUS.AVAILABLE);

        return ResponseEntity.ok("Book returned successfully");
    }

    @PostMapping("/delete-request")
    @ResponseBody
    public ResponseEntity<String> deleteRequest(@RequestBody Map<String, String> payload) {
        String requestId = payload.get("requestId");

        if (requestId == null || requestId.isEmpty()) {
            return ResponseEntity.badRequest().body("Invalid request ID");
        }

        try {
            // Check if the request exists
           BookRequest requestOpt = bookRequestService.getRequestById(UUID.fromString(requestId));
            if (requestOpt == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Request not found");
            }

            // Delete the request
            bookRequestService.deleteRequestById(UUID.fromString(requestId));

            return ResponseEntity.ok("Request deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting request");
        }
    }

    @PostMapping("/get-user")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUser(@RequestBody Map<String, String> payload) {
        String queryType = payload.get("queryType");
        String query = payload.get("query");

        if (query == null || query.isEmpty() || queryType == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid query or query type"));
        }

        try {
            UserContext user;

            switch (queryType) {
                case "email":
                    user = userDataAcessService.getUserWithEmail(query);
                    break;
                case "username":
                    user = userDataAcessService.getUserWithUsername(query);
                    break;
                case "userId":
                    user = userDataAcessService.getUserWithId(UUID.fromString(query));
                    break;
                default:
                    return ResponseEntity.badRequest().body(Map.of("error", "Invalid query type"));
            }

            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
            }

            Map<String, Object> response = new HashMap<>();
            response.put("userId", user.getId());
            response.put("username", user.getUsername() != null ? user.getUsername() : "");
            response.put("email", user.getEmail() != null ? user.getEmail() : "");
            response.put("lastLogin", user.getLast_login());
            response.put("loginType", user.getLogin_type().toString().toUpperCase());
            response.put("status", user.getVerified_user_status() != null ? user.getVerified_user_status() : 0);


            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Server error"));
        }
    }


}