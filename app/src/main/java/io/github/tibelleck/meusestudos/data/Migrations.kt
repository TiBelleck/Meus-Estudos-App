package io.github.tibelleck.meusestudos.data

import androidx.room.migration.Migration

/**
 * Migrações do banco. Cada mudança de tabela ganha uma entrada aqui, para o
 * progresso de quem já usa o app passar inteiro para a versão nova.
 *
 * Exemplo (versão 2 para 3, acrescentando um campo):
 *
 *   val M2_3 = object : Migration(2, 3) {
 *       override fun migrate(db: SupportSQLiteDatabase) {
 *           db.execSQL("ALTER TABLE projects ADD COLUMN videoUrl TEXT NOT NULL DEFAULT ''")
 *       }
 *   }
 *
 * e depois: ALL = arrayOf(M2_3) e AppDatabase.VERSION = 3.
 */
object Migrations {
    val ALL: Array<Migration> = arrayOf()
}
