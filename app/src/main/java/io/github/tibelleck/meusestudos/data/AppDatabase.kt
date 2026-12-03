package io.github.tibelleck.meusestudos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Course::class,
        Step::class,
        Project::class,
        ProjectItem::class,
        StudySession::class,
        MonthReview::class,
    ],
    version = AppDatabase.VERSION,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dao(): StudyDao

    companion object {
        /** Suba este número a cada mudança de tabela e escreva a migração em Migrations.kt. */
        const val VERSION = 2

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "meus_estudos.db",
                )
                    .addMigrations(*Migrations.ALL)
                    // A versão 1 não tinha dados de uso real; pode recomeçar do zero.
                    // Nunca acrescente versões novas aqui: escreva uma migração.
                    .fallbackToDestructiveMigrationFrom(1)
                    .build()
                    .also { instance = it }
            }
    }
}
