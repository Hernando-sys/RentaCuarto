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
class MigracionV1aV4Test {
    /** Verifica que una base histórica Room v1 se migra hasta v4 conservando propiedades, habitaciones, inquilinos y contratos, y creando la garantía pactada. */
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
            .addMigrations(RentaCuartoDatabase.MIGRACION_1_2, RentaCuartoDatabase.MIGRACION_2_3,
                RentaCuartoDatabase.MIGRACION_3_4).build()
        try {
            assertEquals("Casa anterior",nueva.propiedadDao().listar().first().single().nombre)
            assertTrue(nueva.propiedadDao().listar().first().single().activa)
            assertEquals(1,nueva.contratoDao().listar().first().size)
            val garantia=nueva.garantiaDao().buscarPorContrato(1)!!
            assertEquals(50000L,garantia.pactadoCent)
            assertEquals(0L,garantia.recibidoCent)
            assertTrue(nueva.rentaDao().listarAhora(1).isEmpty())
            val columnasRentas = nueva.openHelper.readableDatabase.query("PRAGMA table_info(`rentas`)").use { cursor ->
                buildSet { while (cursor.moveToNext()) add(cursor.getString(1)) }
            }
            assertTrue(columnasRentas.contains("anulada"))
            val columnasAbonos = nueva.openHelper.readableDatabase.query("PRAGMA table_info(`abonos`)").use { cursor ->
                buildSet { while (cursor.moveToNext()) add(cursor.getString(1)) }
            }
            assertTrue(columnasAbonos.contains("abono_referencia_id"))
        } finally { nueva.close(); contexto.deleteDatabase(nombre) }
    }

    /** Comprueba que la migración desde v3 conserva abonos y aplicaciones existentes y permite registrar devoluciones enlazadas. */
    @Test fun migrarDesdeV3ConservaCobrosAplicacionesYPermiteDevolucion() = runBlocking {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val nombre = "migracion_v3_con_cobros_test.db"
        contexto.deleteDatabase(nombre)
        val archivo = contexto.getDatabasePath(nombre)
        archivo.parentFile?.mkdirs()
        val ahora = java.time.LocalDate.now()
        val fechaRentaLocal = ahora.minusDays(20)
        val fechaRenta = fechaRentaLocal.toString()
        val periodoRenta = java.time.YearMonth.from(fechaRentaLocal).toString()
        val fechaPago = ahora.minusDays(10).toString()
        val anterior = SQLiteDatabase.openOrCreateDatabase(archivo, null)
        try {
            anterior.execSQL("PRAGMA foreign_keys=ON")
            anterior.execSQL("""CREATE TABLE `propiedades` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT NOT NULL, `direccion` TEXT NOT NULL, `tipo` TEXT NOT NULL, `notas` TEXT NOT NULL, `activa` INTEGER NOT NULL DEFAULT 1)""")
            anterior.execSQL("""CREATE TABLE `habitaciones` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `propiedad_id` INTEGER NOT NULL, `codigo` TEXT NOT NULL, `descripcion` TEXT NOT NULL, FOREIGN KEY(`propiedad_id`) REFERENCES `propiedades`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
            anterior.execSQL("CREATE INDEX `index_habitaciones_propiedad_id` ON `habitaciones` (`propiedad_id`)")
            anterior.execSQL("CREATE UNIQUE INDEX `index_habitaciones_propiedad_id_codigo` ON `habitaciones` (`propiedad_id`,`codigo`)")
            anterior.execSQL("""CREATE TABLE `inquilinos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombres` TEXT NOT NULL, `dni` TEXT NOT NULL, `telefono` TEXT NOT NULL)""")
            anterior.execSQL("CREATE UNIQUE INDEX `index_inquilinos_dni` ON `inquilinos` (`dni`)")
            anterior.execSQL("""CREATE TABLE `contratos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `habitacion_id` INTEGER NOT NULL, `inquilino_id` INTEGER NOT NULL, `fecha_inicio` TEXT NOT NULL, `fin_pactada` TEXT, `fin_real` TEXT, `primer_vencimiento` TEXT NOT NULL, `renta_mensual_cent` INTEGER NOT NULL, `n_garantia` INTEGER NOT NULL, `n_adelantadas` INTEGER NOT NULL, FOREIGN KEY(`habitacion_id`) REFERENCES `habitaciones`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`inquilino_id`) REFERENCES `inquilinos`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
            anterior.execSQL("CREATE INDEX `index_contratos_habitacion_id` ON `contratos` (`habitacion_id`)")
            anterior.execSQL("CREATE INDEX `index_contratos_inquilino_id` ON `contratos` (`inquilino_id`)")
            anterior.execSQL("""CREATE TABLE `rentas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `contrato_id` INTEGER NOT NULL, `periodo` TEXT NOT NULL, `fecha_vencimiento` TEXT NOT NULL, `renta_base_cent` INTEGER NOT NULL, FOREIGN KEY(`contrato_id`) REFERENCES `contratos`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
            anterior.execSQL("CREATE INDEX `index_rentas_contrato_id` ON `rentas` (`contrato_id`)")
            anterior.execSQL("CREATE UNIQUE INDEX `index_rentas_contrato_id_periodo` ON `rentas` (`contrato_id`,`periodo`)")
            anterior.execSQL("""CREATE TABLE `garantias` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `contrato_id` INTEGER NOT NULL, `pactado_cent` INTEGER NOT NULL, `recibido_cent` INTEGER NOT NULL, `devuelto_cent` INTEGER NOT NULL, `aplicado_cent` INTEGER NOT NULL, `cerrado` INTEGER NOT NULL, FOREIGN KEY(`contrato_id`) REFERENCES `contratos`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
            anterior.execSQL("CREATE UNIQUE INDEX `index_garantias_contrato_id` ON `garantias` (`contrato_id`)")
            anterior.execSQL("""CREATE TABLE `cargos_servicio` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `renta_id` INTEGER NOT NULL, `tipo` TEXT NOT NULL, `descripcion` TEXT NOT NULL, `monto_cent` INTEGER NOT NULL, `anulado` INTEGER NOT NULL, FOREIGN KEY(`renta_id`) REFERENCES `rentas`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
            anterior.execSQL("CREATE INDEX `index_cargos_servicio_renta_id` ON `cargos_servicio` (`renta_id`)")
            anterior.execSQL("""CREATE TABLE `abonos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `contrato_id` INTEGER NOT NULL, `garantia_id` INTEGER, `fecha` TEXT NOT NULL, `monto_cent` INTEGER NOT NULL, `medio` TEXT NOT NULL, `origen` TEXT NOT NULL, `pagador` TEXT, `anulado` INTEGER NOT NULL, FOREIGN KEY(`contrato_id`) REFERENCES `contratos`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`garantia_id`) REFERENCES `garantias`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
            anterior.execSQL("CREATE INDEX `index_abonos_contrato_id` ON `abonos` (`contrato_id`)")
            anterior.execSQL("CREATE INDEX `index_abonos_garantia_id` ON `abonos` (`garantia_id`)")
            anterior.execSQL("""CREATE TABLE `aplicaciones_abono` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `abono_id` INTEGER NOT NULL, `renta_id` INTEGER NOT NULL, `monto_cent` INTEGER NOT NULL, FOREIGN KEY(`abono_id`) REFERENCES `abonos`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`renta_id`) REFERENCES `rentas`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
            anterior.execSQL("CREATE INDEX `index_aplicaciones_abono_abono_id` ON `aplicaciones_abono` (`abono_id`)")
            anterior.execSQL("CREATE INDEX `index_aplicaciones_abono_renta_id` ON `aplicaciones_abono` (`renta_id`)")
            anterior.execSQL("CREATE UNIQUE INDEX `index_aplicaciones_abono_abono_id_renta_id` ON `aplicaciones_abono` (`abono_id`,`renta_id`)")
            anterior.execSQL("""CREATE TABLE `gastos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `propiedad_id` INTEGER NOT NULL, `categoria` TEXT NOT NULL, `fecha` TEXT NOT NULL, `descripcion` TEXT NOT NULL, `monto_cent` INTEGER NOT NULL, `anulado` INTEGER NOT NULL, FOREIGN KEY(`propiedad_id`) REFERENCES `propiedades`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
            anterior.execSQL("CREATE INDEX `index_gastos_propiedad_id` ON `gastos` (`propiedad_id`)")
            anterior.execSQL("CREATE INDEX `index_gastos_propiedad_id_fecha` ON `gastos` (`propiedad_id`,`fecha`)")
            anterior.execSQL("INSERT INTO propiedades VALUES (1,'Casa v3','Calle 3','CASA','',1)")
            anterior.execSQL("INSERT INTO habitaciones VALUES (1,1,'301','')")
            anterior.execSQL("INSERT INTO inquilinos VALUES (1,'Persona v3','90000004','900000004')")
            anterior.execSQL("INSERT INTO contratos VALUES (1,1,1,?,NULL,NULL,?,50000,1,0)", arrayOf(fechaRenta, fechaRenta))
            anterior.execSQL("INSERT INTO rentas VALUES (1,1,?,?,50000)", arrayOf(periodoRenta, fechaRenta))
            anterior.execSQL("INSERT INTO garantias VALUES (1,1,50000,0,0,0,0)")
            anterior.execSQL("INSERT INTO abonos VALUES (1,1,NULL,?,30000,'YAPE','EFECTIVO',NULL,0)", arrayOf(fechaPago))
            anterior.execSQL("INSERT INTO aplicaciones_abono VALUES (1,1,1,30000)")
            anterior.version = 3
        } finally {
            anterior.close()
        }

        val nueva = Room.databaseBuilder(contexto, RentaCuartoDatabase::class.java, nombre)
            .addMigrations(RentaCuartoDatabase.MIGRACION_1_2, RentaCuartoDatabase.MIGRACION_2_3,
                RentaCuartoDatabase.MIGRACION_3_4).build()
        try {
            assertEquals(30000L, nueva.abonoDao().vigentesPorContrato(1).single().montoCent)
            assertEquals(30000L, nueva.aplicacionAbonoDao().listarContratoAhora(1).single().montoCent)
            assertFalse(nueva.rentaDao().buscarPorId(1)!!.anulada)

            com.rentacuarto.data.repository.CobrosRepository(nueva)
                .registrarDevolucion(1, ahora.toString(), 10000L, "TRANSFERENCIA")

            assertEquals(10000L, nueva.abonoDao().devolucionesPorAbono(1).single().montoCent)
            assertEquals(20000L, nueva.aplicacionAbonoDao().listarContratoAhora(1).single().montoCent)
            val fallosFk = nueva.openHelper.readableDatabase.query("PRAGMA foreign_key_check").use { it.count }
            assertEquals(0, fallosFk)
        } finally {
            nueva.close()
            contexto.deleteDatabase(nombre)
        }
    }

}
