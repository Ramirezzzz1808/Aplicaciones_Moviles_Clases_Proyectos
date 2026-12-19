package ec.edu.uta.fisei.bookmanager.application.contracts.repositories;

import java.util.List;

import ec.edu.uta.fisei.bookmanager.domain.entities.Book;

/**
 * Contract used by the application layer to work with books without depending
 * on a specific persistence technology.
 */
public interface BookRepository {
    long add(Book book);
    Book getByCode(int code);
    List<Book> getAll();
    int update(Book book);
    int delete(int code);
}
