package com.example.jemilinworkshop2.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.jemilinworkshop2.model.Book;
import com.example.jemilinworkshop2.service.BookService;

import jakarta.servlet.http.HttpServletResponse;


@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/list")
    public String listBooks(Model model) {
        List<Book> allBooks = bookService.findAll();
        model.addAttribute("books", allBooks);
        return "books";
    }

    @GetMapping("/add")
    public String showForm(Model model) {
        model.addAttribute("book", new Book());
        return "add-book";
    }

    @PostMapping("/save")
    public String saveBook(@ModelAttribute Book book) {
        bookService.save(book);
        return "redirect:/books/list";
    }

// @PostMapping("/add")// Don't know if it works

// public String saveBook(
//         @ModelAttribute Book book,
//         RedirectAttributes redirectAttrs   // Spring provides this automatically
// ) {
//     bookService.save(book);

//     // Flash attributes survive the redirect and are available in the next request
//     redirectAttrs.addFlashAttribute(
//             "successMessage",
//             "Book '" + book.getTitle() + "' added successfully!"
//     );

//     return "redirect:/books";
// }

    // @GetMapping("/{id}")
    // public String viewBook(@PathVariable Long id, Model model) {
    //     Book book = bookService.findById(id).orElse(null);
    //     if (book == null) {
    //         return "redirect:/books/list";
    //     }
    //     model.addAttribute("book", book);
    //     return "book-detail";
    // }
    
  // Step 3: Book Detail Page
@GetMapping("/{id}") // {id} is a URL placeholder
public String bookDetail(
        @PathVariable Long id,        // Spring extracts "2" from /books/2
        Model model,
        HttpServletResponse response
) {
    return bookService.findById(id)
            .map(book -> {
                model.addAttribute("book", book);
                return "book-detail"; // resolves to templates/book-detail.html
            })
            .orElseGet(() -> {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return "error/404"; // resolves to templates/error/404.html
            });
}


    
}
