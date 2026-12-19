package ec.edu.uta.fisei.bookmanager.application.usecases;

import java.util.List;

import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;

public class GetAllBooksUseCase {
    private final BookRepository repository;

    public GetAllBooksUseCase(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> execute() {
        return repository.getAll();
    }
}
