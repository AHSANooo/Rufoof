// PATH: src/main/java/controllers/BookCsvController.java
package rufoof.controllers;

import com.opencsv.CSVReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rufoof.services.BookService;
import rufoof.repositories.UserRepository;

import java.io.InputStreamReader;
import java.util.*;

@RestController
@RequestMapping("/api/books")
public class BookCsvController {

    @Autowired private BookService bookService;
    @Autowired private UserRepository userRepo;

    // CSV upload: header: title,author
    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file, @RequestParam(required=false) Long ownerId) throws Exception {
        int imported = 0;
        List<Map<String,Object>> errors = new ArrayList<>();
        try (CSVReader r = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            String[] header = r.readNext();
            String[] row; int rowNum = 1;
            while ((row = r.readNext()) != null) {
                rowNum++;
                if (row.length==0 || row[0].isBlank()) { errors.add(Map.of("row",rowNum,"error","missing title")); continue; }
                String title = row[0].trim();
                String author = row.length>1?row[1].trim():null;
                bookService.createBook(title, author, ownerId);
                imported++;
            }
        }
        return ResponseEntity.ok(Map.of("imported", imported, "errors", errors));
    }
}
