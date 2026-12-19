package ec.edu.uta.fisei.bookmanager.composition.di;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.application.usecases.CreateBookUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.DeleteBookUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.GetAllBooksUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.GetBookByCodeUseCase;
import ec.edu.uta.fisei.bookmanager.application.usecases.UpdateBookUseCase;

@Module
@InstallIn(SingletonComponent.class)
public final class UseCaseModule {
    private UseCaseModule() {
    }

    @Provides
    public static CreateBookUseCase provideCreateBookUseCase(BookRepository repository) {
        return new CreateBookUseCase(repository);
    }

    @Provides
    public static GetBookByCodeUseCase provideGetBookByCodeUseCase(BookRepository repository) {
        return new GetBookByCodeUseCase(repository);
    }

    @Provides
    public static GetAllBooksUseCase provideGetAllBooksUseCase(BookRepository repository) {
        return new GetAllBooksUseCase(repository);
    }

    @Provides
    public static UpdateBookUseCase provideUpdateBookUseCase(BookRepository repository) {
        return new UpdateBookUseCase(repository);
    }

    @Provides
    public static DeleteBookUseCase provideDeleteBookUseCase(BookRepository repository) {
        return new DeleteBookUseCase(repository);
    }
}
