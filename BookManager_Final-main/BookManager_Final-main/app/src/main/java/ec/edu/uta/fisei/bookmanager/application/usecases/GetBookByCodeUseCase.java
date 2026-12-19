package ec.edu.uta.fisei.bookmanager.application.usecases;

import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;

public final class GetBookByCodeUseCase {
    private final BookRepository repository;

    public GetBookByCodeUseCase(BookRepository repository) {
        this.repository = repository;
    }

    public Book execute(int code) {
        return repository.findByCode(code);
    }
}
