package webchat.libmanagementproject.store.sql;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import webchat.libmanagementproject.enums.BOOK_STATUS;
import webchat.libmanagementproject.entities.BookInfo;

/**
 * Utility class for getting book info from GoogleBooks API
 */
@Service
public final class BookFetchAPI {
    //Books API KEY
    final static private String API_KEY = "AIzaSyCGQ0TsZ86abIbsW7xvu8l8TNrRc6GOv5k";

    private BookFetchAPI() {}

    /**
     * ONLY ACCEPTS ISBN_10 FORMAT
     * @param isbn
     * @return
     */
    private static boolean isValidISBN(String isbn) {
        return isbn.matches("^(\\d{9}[\\dX])$") || isbn.matches("^(97[89]\\d{10})$");
    }

    private static BookInfo jsonParse(String json, String _isbn) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);
        JsonNode volumeInfo = root.get("items").get(0).get("volumeInfo");

        String title = root.get("items").get(0).get("volumeInfo").get("title").asText();

        JsonNode authorsNode = root.get("items").get(0).get("volumeInfo").get("authors");
        String _author = "";
        if (authorsNode != null && authorsNode.isArray()) {
            List<String> authors = new ArrayList<>();
            for (JsonNode authorNode : authorsNode) {
                authors.add(authorNode.asText());
            }
            _author = String.join(", ", authors);
        }

        String publisher = volumeInfo.has("publisher")
                ? volumeInfo.get("publisher").asText()
                : "Unknown";

        String publication_date = volumeInfo.has("publishedDate")
                ? volumeInfo.get("publishedDate").asText()
                : "Unknown";

        String description = volumeInfo.has("description")
                ? volumeInfo.get("description").asText()
                : "No description available";

        String category = volumeInfo.has("mainCategory")
                ? volumeInfo.get("mainCategory").asText()
                : volumeInfo.has("categories") && volumeInfo.get("categories").isArray() && !volumeInfo.get("categories").isEmpty()
                ? volumeInfo.get("categories").get(0).asText()
                : "Unknown";

        String page_count = volumeInfo.has("pageCount")
                ? volumeInfo.get("pageCount").asText()
                : "0";

        //Get image link
        String image_url = "No image link available";
        if (volumeInfo.has("imageLinks")) {
            JsonNode imageLinks = volumeInfo.get("imageLinks");

            if (imageLinks.has("thumbnail")) {
                image_url = imageLinks.get("thumbnail").asText();
            } else if (imageLinks.has("smallThumbnail")) {
                image_url = imageLinks.get("smallThumbnail").asText();
            }
        }


        return new BookInfo(_isbn,title,publication_date,_author,publisher,description,category,page_count,image_url);
    }

    public static String fetchBookInfoJson(String query) throws Exception {
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String apiUrl = "https://www.googleapis.com/books/v1/volumes?q=isbn:" + encodedQuery + "&key=" + API_KEY;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Optional: check status code
        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to fetch book data: " + response.statusCode());
        }

        return response.body(); // This is the raw JSON string
    }

    public static BookInfo getBookInfo(String isbn) throws Exception {
        if (isValidISBN(isbn)) {
            String info = fetchBookInfoJson(isbn);
            BookInfo new_book = jsonParse(info,isbn);
            new_book.setStatus(BOOK_STATUS.AVAILABLE);
            return new_book;
        }
        return null; //Handle later through a UI call message
    }
}
