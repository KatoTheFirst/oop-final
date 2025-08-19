package webchat.libmanagementproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import webchat.libmanagementproject.entities.BookInfo;
import webchat.libmanagementproject.store.sql.BookFetchAPI;
import webchat.libmanagementproject.store.sql.BookInfoRepository;
import webchat.libmanagementproject.store.sql.BookInfoService;

@SpringBootApplication
public class LibManagementProjectApplication{
    public static void main(String[] args) throws Exception{
        SpringApplication.run(LibManagementProjectApplication.class, args);
    }
}
