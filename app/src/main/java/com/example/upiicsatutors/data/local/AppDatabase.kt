package com.example.upiicsatutors.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        AlumnoEntity::class,
        MateriaEntity::class,
        TutorMateriaCrossRef::class,
        DisponibilidadTutorEntity::class,
        AsesoriaEntity::class,
        ResenaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dao(): UpiicsaTutorsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "upiicsa_tutors_db"
                )
                    .addCallback(SeedCatalogoCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class SeedCatalogoCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        database.dao().upsertMaterias(catalogoInicialUpiicsa())
                    }
                }
            }
        }

        fun catalogoInicialUpiicsa(): List<MateriaEntity> = listOf(
            MateriaEntity(1, "Cálculo Diferencial e Integral", "Matemáticas", "Tronco Común"),
            MateriaEntity(2, "Álgebra Lineal", "Matemáticas", "Tronco Común"),
            MateriaEntity(3, "Matemáticas Discretas", "Matemáticas", "Ingeniería en Informática"),
            MateriaEntity(4, "Probabilidad y Estadística", "Matemáticas", "Tronco Común"),
            MateriaEntity(5, "Fundamentos de Programación", "Computación", "Ingeniería en Informática"),
            MateriaEntity(6, "Programación Orientada a Objetos", "Computación", "Ingeniería en Informática"),
            MateriaEntity(7, "Estructuras de Datos", "Computación", "Ingeniería en Informática"),
            MateriaEntity(8, "Bases de Datos", "Informática", "Ingeniería en Informática"),
            MateriaEntity(9, "Sistemas Operativos", "Informática", "Ingeniería en Informática"),
            MateriaEntity(10, "Ingeniería de Software", "Informática", "Ingeniería en Informática"),
            MateriaEntity(11, "Redes y Conectividad", "Informática", "Ingeniería en Informática"),
            MateriaEntity(12, "Arquitectura de Computadoras", "Computación", "Ingeniería en Informática")
        )
    }
}