package com.example.spring7vue;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/foo")
public class FooController {

  @GetMapping
  public String index() {
    return "foo index";
  }

  @GetMapping("/bar")
  public List<String> getList() {
    return List.of("aa", "bb", "cc");
  }

  @GetMapping("/books")
  public List<TheBook> getBooks() {
    return List.of(
      new TheBook("123", "Book A", "0000"),
      new TheBook("234", "Book B", "1111")
    );
  }
}
