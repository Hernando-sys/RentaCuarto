package com.rentacuarto

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rentacuarto.data.local.RentaCuartoDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Migra un archivo real con las cuatro tablas v1 y verifica que conserva los datos. */
@RunWith(AndroidJUnit4::class)
class MigracionV1aV3Test {
    @Test fun migrarArchivoV1ConservaContratosYCreaGarantiaPactada() = runBlocking {
        val contexto=InstrumentationRegistry.getInstrumentation().targetContext
        val nombre="migracion_beta_test.db"
        contexto.deleteDatabase(nombre)
        val archivo=contexto.getDatabasePath(nombre)
        archivo.parentFile?.mkdirs()
        val anterior=SQLiteDatabase.openOrCreateDatabase(archivo,null)
        try {
            anterior.execSQL("""CREATE TABLE IF NOT EXISTS `propiedades` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT NOT NULL, `direccion` TEXT NOT NULL, `tipo` TEXT NOT NULL, `notas` TEXT NOT NULL)""")
            anterior.execSQL("""CREATE TABLE IF NOT EXISTS `habitaciones` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `propiedad_id` INTEGER NOT NULL, `codigo` TEXT NOT NULL, `descripcion` TEXT NOT NULL, FOREIGN KEY(`propiedad_id`) REFERENCES `propiedades`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
            anterior.execSQL("CREATE INDEX IF NOT EXISTS `index_habitaciones_propiedad_id` ON `habitaciones` (`propiedad_id`)")
            anterior.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_habitaciones_propiedad_id_codigo` ON `habitaciones` (`propiedad_id`, `codigo`)")
            anterior.execSQL("""CREATE TABLE IF NOT EXISTS `inquilinos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombres` TEXT NOT NULL, `dni` TEXT NOT NULL, `telefono` TEXT NOT NULL)""")
            anterior.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_inquilinos_dni` ON `inquilinos` (`dni`)")
            anterior.execSQL("""CREATE TABLE IF NOT EXISTS `contratos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `habitacion_id` INTEGER NOT NULL, `inquilino_id` INTEGER NOT NULL, `fecha_inicio` TEXT NOT NULL, `fin_pactada` TEXT, `fin_real` TEXT, `primer_vencimiento` TEXT NOT NULL, `renta_mensual_cent` INTEGER NOT NULL, `n_garantia` INTEGER NOT NULL, `n_adelantadas` INTEGER NOT NULL, FOREIGN KEY(`habitacion_id`) REFERENCES `habitaciones`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`inquilino_id`) REFERENCES `inquilinos`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
            anterior.execSQL("CREATE INDEX IF NOT EXISTS `index_contratos_habitacion_id` ON `contratos` (`habitacion_id`)")
            anterior.execSQL("CREATE INDEX IF NOT EXISTS `index_contratos_inquilino_id` ON `contratos` (`inquilino_id`)")
            anterior.execSQL("INSERT INTO propiedades VALUES (1,'Casa anterior','Calle 1','CASA','')")
            anterior.execSQL("INSERT INTO habitaciones VALUES (1,1,'101','')")
            anterior.execSQL("INSERT INTO inquilinos VALUES (1,'Persona anterior','90000003','900000003')")
            anterior.execSQL("INSERT INTO contratos VALUES (1,1,1,'2026-01-01',NULL,NULL,'2026-01-10',50000,1,0)")
            anterior.version=1
        } finally { anterior.close() }
        val nueva=Room.databaseBuilder(contexto,RentaCuartoDatabase::class.java,nombre)
            .addMigrations(RentaCuartoDatabase.MIGRACION_1_2, RentaCuartoDatabase.MIGRACION_2_3).build()
        try {
            assertEquals("Casa anterior",nueva.propiedadDao().listar().first().single().nombre)
            assertTrue(nueva.propiedadDao().listar().first().single().activa)
            assertEquals(1,nueva.contratoDao().listar().first().size)
            val garantia=nueva.garantiaDao().buscarPorContrato(1)!!
            assertEquals(50000L,garantia.pactadoCent)
            assertEquals(0L,garantia.recibidoCent)
            assertTrue(nueva.rentaDao().listarAhora(1).isEmpty())
        } finally { nueva.close(); contexto.deleteDatabase(nombre) }
    }
}
