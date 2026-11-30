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
            MateriaEntity(1, "Álgebra Lineal", "Matemáticas", "Tronco Común"),
            MateriaEntity(2, "Cálculo Diferencial e Integral", "Matemáticas", "Tronco Común"),
            MateriaEntity(3, "Probabilidad y Estadística", "Matemáticas", "Tronco Común"),
            MateriaEntity(4, "Fundamentos de Programación", "Computación", "Ing. en Informática"),
            MateriaEntity(5, "Programación Orientada a Objetos", "Computación", "Ing. en Informática"),
            MateriaEntity(6, "Estructuras de Datos", "Computación", "Ing. en Informática"),
            MateriaEntity(7, "Bases de Datos", "Informática", "Ing. en Informática"),
            MateriaEntity(8, "Sistemas Operativos", "Informática", "Ing. en Informática"),
            MateriaEntity(9, "Redes de Computadoras", "Informática", "Ing. en Informática"),
            MateriaEntity(10, "Contabilidad de Costos", "Finanzas", "Tronco Común"),
            MateriaEntity(11, "Ingeniería Económica", "Economía", "Tronco Común"),
            MateriaEntity(12, "Administración Integral", "Administración", "Tronco Común")
        )
    }
}