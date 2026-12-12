package com.example.projetfinal.donnees

import android.content.Context
import androidx.room.*

@Database(entities = [Utilisateur::class, Favori::class], version = 2, exportSchema = false)
@TypeConverters(Convertisseurs::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun utilisateurDao(): UtilisateurDao
    abstract fun favoriDao(): FavoriDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun obtenir(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "projetfinal.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}