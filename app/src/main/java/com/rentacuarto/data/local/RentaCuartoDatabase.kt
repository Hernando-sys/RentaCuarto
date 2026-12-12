package com.rentacuarto.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rentacuarto.data.local.dao.*
import com.rentacuarto.data.local.entity.*

/**
 * Base local oficial: diez entidades persistentes del documento UML.
 * v1: propiedades, habitaciones, inquilinos y contratos.
 * v2: agrega seis tablas económicas SIN modificar las tablas v1.
 * La actualización es incremental: no se permite fallback destructivo.
 */
@Database(
    entities = [PropiedadEntity::class, HabitacionEntity::class,
        InquilinoEntity::class, ContratoEntity::class, RentaEntity::class,
        CargoServicioEntity::class, AbonoEntity::class, AplicacionAbonoEntity::class,
        GarantiaEntity::class, GastoEntity::class],
    version = 4, exportSchema = true
)
abstract class RentaCuartoDatabase : RoomDatabase() {
    /** Proporciona el acceso Room a las consultas y escrituras de propiedades. */
    abstract fun propiedadDao(): PropiedadDao
    /** Proporciona el acceso Room a las consultas y escrituras de habitaciones. */
    abstract fun habitacionDao(): HabitacionDao
    /** Proporciona el acceso Room a las consultas y escrituras de inquilinos. */
    abstract fun inquilinoDao(): InquilinoDao
    /** Proporciona el acceso Room a las consultas y escrituras de contratos. */
    abstract fun contratoDao(): ContratoDao
    /** Proporciona el acceso Room a las consultas y escrituras de rentas. */
    abstract fun rentaDao(): RentaDao
    /** Proporciona el acceso Room a los cargos asociados a cada renta. */
    abstract fun cargoServicioDao(): CargoServicioDao
    /** Proporciona el acceso Room a los cobros, devoluciones y aplicaciones de garantía. */
    abstract fun abonoDao(): AbonoDao
    /** Proporciona el acceso Room al detalle de distribución de los abonos. */
    abstract fun aplicacionAbonoDao(): AplicacionAbonoDao
    /** Proporciona el acceso Room a los saldos pactados y movimientos agregados de garantía. */
    abstract fun garantiaDao(): GarantiaDao
    /** Proporciona el acceso Room al registro de gastos por propiedad. */
    abstract fun gastoDao(): GastoDao

    companion object {
        @Volatile private var instancia: RentaCuartoDatabase? = null

        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE IF NOT EXISTS `rentas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `contrato_id` INTEGER NOT NULL, `periodo` TEXT NOT NULL, `fecha_vencimiento` TEXT NOT NULL, `renta_base_cent` INTEGER NOT NULL, FOREIGN KEY(`contrato_id`) REFERENCES `contratos`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_rentas_contrato_id` ON `rentas` (`contrato_id`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_rentas_contrato_id_periodo` ON `rentas` (`contrato_id`, `periodo`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `garantias` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `contrato_id` INTEGER NOT NULL, `pactado_cent` INTEGER NOT NULL, `recibido_cent` INTEGER NOT NULL, `devuelto_cent` INTEGER NOT NULL, `aplicado_cent` INTEGER NOT NULL, `cerrado` INTEGER NOT NULL, FOREIGN KEY(`contrato_id`) REFERENCES `contratos`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_garantias_contrato_id` ON `garantias` (`contrato_id`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `cargos_servicio` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `renta_id` INTEGER NOT NULL, `tipo` TEXT NOT NULL, `descripcion` TEXT NOT NULL, `monto_cent` INTEGER NOT NULL, `anulado` INTEGER NOT NULL, FOREIGN KEY(`renta_id`) REFERENCES `rentas`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_cargos_servicio_renta_id` ON `cargos_servicio` (`renta_id`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `abonos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `contrato_id` INTEGER NOT NULL, `garantia_id` INTEGER, `fecha` TEXT NOT NULL, `monto_cent` INTEGER NOT NULL, `medio` TEXT NOT NULL, `origen` TEXT NOT NULL, `pagador` TEXT, `anulado` INTEGER NOT NULL, FOREIGN KEY(`contrato_id`) REFERENCES `contratos`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`garantia_id`) REFERENCES `garantias`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_abonos_contrato_id` ON `abonos` (`contrato_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_abonos_garantia_id` ON `abonos` (`garantia_id`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `aplicaciones_abono` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `abono_id` INTEGER NOT NULL, `renta_id` INTEGER NOT NULL, `monto_cent` INTEGER NOT NULL, FOREIGN KEY(`abono_id`) REFERENCES `abonos`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT, FOREIGN KEY(`renta_id`) REFERENCES `rentas`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_aplicaciones_abono_abono_id` ON `aplicaciones_abono` (`abono_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_aplicaciones_abono_renta_id` ON `aplicaciones_abono` (`renta_id`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_aplicaciones_abono_abono_id_renta_id` ON `aplicaciones_abono` (`abono_id`, `renta_id`)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS `gastos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `propiedad_id` INTEGER NOT NULL, `categoria` TEXT NOT NULL, `fecha` TEXT NOT NULL, `descripcion` TEXT NOT NULL, `monto_cent` INTEGER NOT NULL, `anulado` INTEGER NOT NULL, FOREIGN KEY(`propiedad_id`) REFERENCES `propiedades`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT)""")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_gastos_propiedad_id` ON `gastos` (`propiedad_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_gastos_propiedad_id_fecha` ON `gastos` (`propiedad_id`, `fecha`)")
                // Backfill: los contratos existentes solo registran garantía PACTADA.
                db.execSQL("""INSERT INTO garantias (contrato_id,pactado_cent,recibido_cent,devuelto_cent,aplicado_cent,cerrado)
                    SELECT id, renta_mensual_cent*n_garantia, 0, 0, 0, 0
                    FROM contratos WHERE n_garantia > 0""")
            }
        }

        /** v3: permite archivar inmuebles sin borrar habitaciones, contratos ni gastos. */
        val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `propiedades` ADD COLUMN `activa` INTEGER NOT NULL DEFAULT 1")
            }
        }

        /** v4: identifica devoluciones de abonos y permite conservar rentas anuladas tras un cierre contractual. */
        val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `rentas` ADD COLUMN `anulada` INTEGER NOT NULL DEFAULT 0")
                // Se reconstruyen también las aplicaciones: SQLite no permite eliminar
                // abonos mientras la tabla hija conserva una FK que los referencia.
                db.execSQL("""CREATE TABLE `abonos_nueva` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `contrato_id` INTEGER NOT NULL,
                    `garantia_id` INTEGER,
                    `abono_referencia_id` INTEGER,
                    `fecha` TEXT NOT NULL,
                    `monto_cent` INTEGER NOT NULL,
                    `medio` TEXT NOT NULL,
                    `origen` TEXT NOT NULL,
                    `pagador` TEXT,
                    `anulado` INTEGER NOT NULL,
                    FOREIGN KEY(`contrato_id`) REFERENCES `contratos`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`garantia_id`) REFERENCES `garantias`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`abono_referencia_id`) REFERENCES `abonos_nueva`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )""")
                db.execSQL("""INSERT INTO `abonos_nueva` (`id`,`contrato_id`,`garantia_id`,`abono_referencia_id`,`fecha`,`monto_cent`,`medio`,`origen`,`pagador`,`anulado`)
                    SELECT `id`,`contrato_id`,`garantia_id`,NULL,`fecha`,`monto_cent`,`medio`,`origen`,`pagador`,`anulado` FROM `abonos`""")
                db.execSQL("""CREATE TABLE `aplicaciones_abono_nueva` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `abono_id` INTEGER NOT NULL,
                    `renta_id` INTEGER NOT NULL,
                    `monto_cent` INTEGER NOT NULL,
                    FOREIGN KEY(`abono_id`) REFERENCES `abonos_nueva`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                    FOREIGN KEY(`renta_id`) REFERENCES `rentas`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                )""")
                db.execSQL("""INSERT INTO `aplicaciones_abono_nueva` (`id`,`abono_id`,`renta_id`,`monto_cent`)
                    SELECT `id`,`abono_id`,`renta_id`,`monto_cent` FROM `aplicaciones_abono`""")
                db.execSQL("DROP TABLE `aplicaciones_abono`")
                db.execSQL("DROP TABLE `abonos`")
                db.execSQL("ALTER TABLE `abonos_nueva` RENAME TO `abonos`")
                db.execSQL("ALTER TABLE `aplicaciones_abono_nueva` RENAME TO `aplicaciones_abono`")
                db.execSQL("CREATE INDEX `index_abonos_contrato_id` ON `abonos` (`contrato_id`)")
                db.execSQL("CREATE INDEX `index_abonos_garantia_id` ON `abonos` (`garantia_id`)")
                db.execSQL("CREATE INDEX `index_abonos_abono_referencia_id` ON `abonos` (`abono_referencia_id`)")
                db.execSQL("CREATE INDEX `index_aplicaciones_abono_abono_id` ON `aplicaciones_abono` (`abono_id`)")
                db.execSQL("CREATE INDEX `index_aplicaciones_abono_renta_id` ON `aplicaciones_abono` (`renta_id`)")
                db.execSQL("CREATE UNIQUE INDEX `index_aplicaciones_abono_abono_id_renta_id` ON `aplicaciones_abono` (`abono_id`, `renta_id`)")
            }
        }

        /** Devuelve la instancia única de la base de datos local y aplica las migraciones registradas. */
        fun obtener(contexto: Context): RentaCuartoDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(contexto.applicationContext,
                    RentaCuartoDatabase::class.java, "rentacuarto.db")
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4)
                    .build().also { instancia = it }
            }
    }
}
