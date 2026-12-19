package ec.edu.uta.fisei.bookmanager.application.contracts.repositories;

import java.util.List;

import ec.edu.uta.fisei.bookmanager.domain.entities.Book;

public interface BookRepository {
    long create(Book book);
    Book findByCode(int code);
    List<Book> findAll();
    int update(Book book);
    int deleteByCode(int code);
}
