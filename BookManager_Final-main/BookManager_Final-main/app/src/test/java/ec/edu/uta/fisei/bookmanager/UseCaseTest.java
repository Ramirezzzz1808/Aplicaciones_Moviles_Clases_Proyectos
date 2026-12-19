package ec.edu.uta.fisei.bookmanager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.application.usecases.CreateBookUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.GetAllBooksUseCase;
import ec.edu.uta.fisei.bookmanager.domain.entities.Book;

public class UseCaseTest {
    @Test
    public void createBookDelegatesToRepository() {
        FakeBookRepository repository = new FakeBookRepository();
        CreateBookUseCase useCase = new CreateBookUseCase(repository);
        Book book = new Book("Autor", "Descripción", 10.0);

        long result = useCase.execute(book);

        assertEquals(1L, result);
        assertSame(book, repository.lastCreatedBook);
    }

    @Test
    public void getAllBooksReturnsRepositoryData() {
        FakeBookRepository repository = new FakeBookRepository();
        repository.books.add(new Book(1, "Autor", "Descripción", 10.0));
        GetAllBooksUseCase useCase = new GetAllBooksUseCase(repository);

        List<Book> result = useCase.execute();

        assertEquals(1, result.size());
    }

    private static final class FakeBookRepository implements BookRepository {
        private final List<Book> books = new ArrayList<>();
        private Book lastCreatedBook;

        @Override
        public long create(Book book) {
            lastCreatedBook = book;
            return 1L;
        }

        @Override
        public Book findByCode(int code) {
            return null;
        }

        @Override
        public List<Book> findAll() {
            return books;
        }

        @Override
        public int update(Book book) {
            return 0;
        }

        @Override
        public int deleteByCode(int code) {
            return 0;
        }
    }
}
