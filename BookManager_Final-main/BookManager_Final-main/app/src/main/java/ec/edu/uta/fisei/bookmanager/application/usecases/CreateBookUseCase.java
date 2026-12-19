package ec.edu.uta.fisei.bookmanager.application.usecases;

import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;

public final class CreateBookUseCase {
    private final BookRepository repository;

    public CreateBookUseCase(BookRepository repository) {
        this.repository = repository;
    }

    public long execute(Book book) {
        return repository.create(book);
    }
}
