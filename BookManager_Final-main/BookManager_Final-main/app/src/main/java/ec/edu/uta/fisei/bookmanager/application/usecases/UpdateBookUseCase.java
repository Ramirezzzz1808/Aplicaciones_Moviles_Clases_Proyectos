package ec.edu.uta.fisei.bookmanager.application.usecases;

import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;

public final class UpdateBookUseCase {
    private final BookRepository repository;

    public UpdateBookUseCase(BookRepository repository) {
        this.repository = repository;
    }

    public int execute(Book book) {
        return repository.update(book);
    }
}
