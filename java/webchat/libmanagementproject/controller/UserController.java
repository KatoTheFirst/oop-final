package webchat.libmanagementproject.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import webchat.libmanagementproject.entities.*;
import webchat.libmanagementproject.store.sql.BookInfoService;
import webchat.libmanagementproject.store.sql.BookRequestService;
import webchat.libmanagementproject.store.sql.UserDataModService;
import webchat.libmanagementproject.store.sql.update_view.UserDataPreload;

import java.util.*;

@Controller
@RequestMapping("/user")
public class UserController {
    @Autowired
    BookInfoService bookInfoService;

    @Autowired
    BookRequestService bookRequestService;

    @Autowired
    UserContext userContext;
    @Autowired
    private UserDataModService userDataModService;
    @Autowired
    private UserDataPreload userDataPreload;

    /**
     * Reloads the pagination + returns the user.html view
     * @param model
     * @return
     */
    @GetMapping("/reload")
    public String reload(@RequestParam (required = false) String query, Model model) {
        loadUserProfile(model);
        userDashboard(0,20, model);
        userSearch(query, 0, 20, model);
        getCurrentBorrowings(model);
        updateStats(model);
        return "user";
    }

    private void reloadInternal(Model model) {
        userDashboard(0,20, model);
        getCurrentBorrowings(model);
    }

    private void userDashboard(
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

        System.out.println("RELOADING PAGE: " + page);
        System.out.println("Books found on page " + page + ": " + bookPage.getContent().size());


        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());
    }


    private void getCurrentBorrowings(Model model) {
        List<BookRequest> borrowings = bookRequestService.getCurrentBorrowingsForUser(userContext.getId());

        List<BookRequestInfo> info = new ArrayList<BookRequestInfo>();

        if(!borrowings.isEmpty()) {
            for(BookRequest bookRequest : borrowings) {
                BookInfo book = bookInfoService.getBookById(bookRequest.getBookId());

                if(book != null){
                     BookRequestInfo bookRequestInfo = new BookRequestInfo(
                            bookRequest.getUserId(),
                            bookRequest.getRequestId(),
                            bookRequest.getBookId(),
                            book.getTitle(), book.getAuthor(),
                            bookRequest.getStatus(), bookRequest.getRequestDate(),
                            bookRequest.getDeadlineDate()
                    );
                    info.add(bookRequestInfo);
                }

            }
        }

        model.addAttribute("borrowings", info);
    }


   private void loadDashboard(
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

        // Borrowings always loaded
        List<BookRequest> borrowings = bookRequestService.getCurrentBorrowingsForUser(userContext.getId());
        List<BookRequestInfo> borrowingsInfo = new ArrayList<>();

        if(!borrowings.isEmpty()){
            for (BookRequest br : borrowings) {
                BookInfo book = bookInfoService.getBookById(br.getBookId());
                if(book != null){
                    borrowingsInfo.add(new BookRequestInfo(
                            br.getUserId(),
                            br.getRequestId(),
                            br.getBookId(),
                            book.getTitle(),
                            book.getAuthor(),
                            br.getStatus(),
                            br.getRequestDate(),
                            br.getDeadlineDate()
                    ));
                }
            }
        }
        model.addAttribute("borrowings", borrowingsInfo);
    }

    private void loadUserProfile(Model model) {
        Map<String, Object> profile = new HashMap<>();

        userDataPreload.preloadContext(userContext.getId());

        if (userContext != null) {
            profile.put("id", userContext.getId());
            profile.put("username", Optional.ofNullable(userContext.getUsername()).orElse(""));
            profile.put("email", Optional.ofNullable(userContext.getEmail()).orElse(""));
            profile.put("lastLogin", userContext.getLast_login());
            profile.put("password", Optional.ofNullable(userContext.getPassword()).orElse(""));
            profile.put("loginType", userContext.getLogin_type().toString().toUpperCase());
        } else {
            // Provide safe defaults when userContext itself is null
            profile.put("id", null);
            profile.put("username", "");
            profile.put("email", "");
            profile.put("lastLogin", null);
            profile.put("password", "");
            profile.put("loginType", "UNKNOWN");
        }

        model.addAttribute("user", profile);
    }

    // Gets stats
    // Call GET request javascript to endpoint.
    private void updateStats(
            Model model
    ){
        long borrowedCount = bookRequestService.getBorrowCountById(userContext.getId());
        long pendingRequests =  bookRequestService.getPendingCountById(userContext.getId());
        long overdueCount = bookRequestService.getOverdueCountById(userContext.getId());

        Map<String, Object> stats = new HashMap<>();
        stats.put("borrow", borrowedCount);
        stats.put("pending", pendingRequests);
        stats.put("overdue", overdueCount);

        model.addAttribute("stats", stats);
    }



    private void userSearch(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model
    ) {
        reloadInternal(model);
        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        Page<BookInfo> bookPage = bookInfoService.searchPaged(query, pageable);

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("search", query);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());

        loadDashboard(query, page, size, model);
    }

    @PostMapping("/make-request")
    public String userBookRequest(@RequestParam("book_id") UUID book_id, Model model) {

        UUID user_id = userContext.getId();

        bookRequestService.createRequest(user_id, book_id);

        return "redirect:/user/reload";
    }

    @PostMapping("/update-profile")
    public ResponseEntity<String> updateProfile(@RequestBody UserProfileUpdateRequest request, Model model) {
        try {
            userDataModService.updateUserProfile(request);
            return ResponseEntity.ok("Profile updated successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        // invalidate session if needed
        session.invalidate();
        // return auth page view

        return "user_auth"; // <-- Thymeleaf template "auth.html"
    }
}
