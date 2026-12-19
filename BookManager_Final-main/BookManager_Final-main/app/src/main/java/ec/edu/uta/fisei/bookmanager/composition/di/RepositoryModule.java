package ec.edu.uta.fisei.bookmanager.composition.di;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import ec.edu.uta.fisei.bookmanager.application.contracts.repositories.BookRepository;
import ec.edu.uta.fisei.bookmanager.infrastructure.repositories.SQLiteBookRepository;

@Module
@InstallIn(SingletonComponent.class)
public abstract class RepositoryModule {
    @Binds
    @Singleton
    public abstract BookRepository bindBookRepository(SQLiteBookRepository repository);
}
