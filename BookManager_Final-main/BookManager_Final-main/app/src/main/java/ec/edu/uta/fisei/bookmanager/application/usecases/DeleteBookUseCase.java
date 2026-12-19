package ec.edu.uta.fisei.bookmanager.application.usecases;

import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;

public final class DeleteBookUseCase {
    private final BookRepository repository;

    public DeleteBookUseCase(BookRepository repository) {
        this.repository = repository;
    }

    public int execute(int code) {
        return repository.deleteByCode(code);
    }
}
