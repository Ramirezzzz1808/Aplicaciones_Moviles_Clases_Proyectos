package ec.edu.uta.fisei.bookmanager.composition.di;

import android.content.Context;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import ec.edu.uta.fisei.bookmanager.infrastructure.persistence.BookDatabaseHelper;

@Module
@InstallIn(SingletonComponent.class)
public final class DatabaseModule {
    private DatabaseModule() {
    }

    @Provides
    @Singleton
    public static BookDatabaseHelper provideBookDatabaseHelper(
            @ApplicationContext Context context) {
        return new BookDatabaseHelper(context);
    }
}
