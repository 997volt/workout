package com.example.androidapp.data.local

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidapp.data.runSeedRepairs
import com.example.androidapp.repoRoot
import com.google.common.truth.Truth.assertThat
import org.json.JSONObject
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Every migration, applied to a store built from the schema it claims to upgrade (ROADMAP B286).
 *
 * The per-migration tests hand-build the tables they touch and call one migration object directly,
 * which is why they can say nothing about the result: Room's own validation never runs, and a
 * migration that produces the wrong type, constraint or index would pass there and refuse to open
 * on the first device after an upgrade — with no destructive fallback, so the app cannot start.
 *
 * This test builds the **whole** old schema from its exported JSON (the file that shipped with that
 * version), puts a real row in every table, lets Room run the chain, and lets Room validate the
 * result. The negative case is the proof that the validation is live: a no-op 10 → 11 is refused.
 *
 * `room-testing`'s `MigrationTestHelper` would do the same thing; it is not a dependency this
 * repository carries, and adding one is a decision of its own (AGENTS.md), so the schema is read
 * from the committed JSON instead.
 */
@RunWith(AndroidJUnit4::class)
class MigrationSchemaTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val opened = mutableListOf<String>()

    @After
    fun tearDown() {
        opened.forEach { name -> context.deleteDatabase(name) }
    }

    @Test
    fun everyMigratedStore_opensUnderRoomAndKeepsItsRow() {
        val broken = (1 until versions().max())
            .filterNot { it in NEVER_SHIPPED }
            .mapNotNull { from -> upgradeAndCheck(from) }

        assertThat(broken).isEmpty()
    }

    @Test
    fun aMigrationThatChangesNothing_isRefused() {
        // 10 -> 11 adds two columns. A migration that does not add them must fail validation; if this
        // test passes, the check above is proving something.
        val name = "migration-schema-noop.db"
        createStore(name, 10)
        opened += name

        val room = Room.databaseBuilder(context, WorkoutDatabase::class.java, name)
            .addMigrations(
                object : Migration(10, 11) {
                    override fun migrate(db: SupportSQLiteDatabase) = Unit
                },
            )
            .build()
        try {
            assertThat(runCatching { room.openHelper.writableDatabase }.exceptionOrNull()).isNotNull()
        } finally {
            room.close()
        }
    }

    /**
     * Schema 28 drops the write log and keeps the baseline (N396).
     *
     * The chain test above skips a table a later step deliberately removes, so it cannot prove the DROP
     * happened: Room validates the tables it expects and tolerates an extra one. This reads sqlite_master
     * itself, which is the only assertion that would fail if the migration forgot its one statement.
     */
    @Test
    fun schema28_dropsTheWriteLog_andKeepsTheBaseline() {
        val name = "migration-write-log-drop.db"
        createStore(name, 27)
        opened += name

        assertThat(openThroughRoom(name)).isNull()

        val tables = tableNames(name)
        assertThat(tables).doesNotContain("progression_writes")
        assertThat(tables).contains("progression_baselines")
    }

    /**
     * Every 1–10 rating becomes the level N381's mapping states, not merely *a* level.
     *
     * The opening test proves the schema and the rows survive; it cannot prove the *values* are right, and
     * a table rebuild that copied every score as "low" would pass it. So a store at 26 gets one sore row per
     * point of the old scale and one feel of 5, the chain runs, and the eight boundaries are read back:
     * 1–2 low, 3–4 medium, 5–7 high, 8–10 very high — the same table the backup reader applies to a file
     * written before N381, which is what keeps a migrated row and a restored one the same.
     */
    @Test
    fun theRatingsMigrate_toTheLevelsTheMappingStates() {
        val name = "migration-rating-levels.db"
        createStore(name, 26)
        opened += name
        plantScores(name)

        assertThat(openThroughRoom(name)).isNull()

        assertThat(migratedLevels(name)).isEqualTo(EXPECTED_LEVELS)
        assertThat(migratedFeel(name)).isEqualTo("HIGH")
    }

    /**
     * One sore row per point of the old scale, and a feel of 5 on the planted exercise row.
     *
     * The opening test plants one row per table with its columns' defaults; this adds the values the
     * mapping has to read, so the assertion below is about *levels* rather than about survival.
     */
    private fun plantScores(name: String) {
        SQLiteDatabase.openDatabase(
            context.getDatabasePath(name).path,
            null,
            SQLiteDatabase.OPEN_READWRITE,
        ).use { database ->
            database.beginTransaction()
            (1..10).forEach { score ->
                database.execSQL(
                    "INSERT INTO session_sore_muscles " +
                        "(id, sessionId, muscle, score, position, createdAt, updatedAt) " +
                        "VALUES ('sore-$score', ?, 'QUADS', $score, 0, 1, 1)",
                    arrayOf(ROW_ID),
                )
            }
            database.execSQL("UPDATE session_exercises SET muscleFeel = 5 WHERE id = ?", arrayOf(ROW_ID))
            database.setTransactionSuccessful()
            database.endTransaction()
        }
    }

    /** Every sore row's level after the chain, keyed by the score its id carries. */
    private fun migratedLevels(name: String): Map<Int, String> {
        val levels = mutableMapOf<Int, String>()
        SQLiteDatabase.openDatabase(
            context.getDatabasePath(name).path,
            null,
            SQLiteDatabase.OPEN_READONLY,
        ).use { database ->
            database.rawQuery(LEVELS_QUERY, null).use { cursor -> collectLevels(cursor, levels) }
        }
        return levels
    }

    private fun collectLevels(cursor: Cursor, into: MutableMap<Int, String>) {
        while (cursor.moveToNext()) {
            val score = cursor.getString(0)?.removePrefix("sore-")?.toIntOrNull() ?: continue
            into[score] = cursor.getString(1)
        }
    }

    /** The exercise's feel as the rebuilt `session_exercises` states it. */
    private fun migratedFeel(name: String): String? =
        SQLiteDatabase.openDatabase(
            context.getDatabasePath(name).path,
            null,
            SQLiteDatabase.OPEN_READONLY,
        ).use { database ->
            database.rawQuery(
                "SELECT muscleFeel FROM session_exercises WHERE id = ?",
                arrayOf(ROW_ID),
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }

    /** The failure this version produced, or null when the migrated store opened and kept its row. */
    private fun upgradeAndCheck(from: Int): String? {
        val name = "migration-schema-$from.db"
        createStore(name, from)
        opened += name

        // Opening is the assertion: Room runs the chain and validates the schema the migrations
        // produced, and throws `Migration didn't properly handle...` when it does not match.
        val failure = openThroughRoom(name)
        if (failure != null) return "from $from: $failure"

        // **Every** planted row, not only the exercises one (B318): the step from 14 to 15 alters
        // `template_sets` and 13 to 14 alters `session_exercises`, and a migration that dropped either
        // table's rows would have passed while the exercises row sat there.
        val lost = missingPlantedRows(name, from)
        return if (lost.isEmpty()) {
            null
        } else {
            "from $from: the row written before the chain did not survive it in ${lost.joinToString()}"
        }
    }

    private fun openThroughRoom(name: String): String? {
        val room = Room.databaseBuilder(context, WorkoutDatabase::class.java, name)
            .addMigrations(*ALL_MIGRATIONS.toTypedArray())
            .addCallback(
                object : RoomDatabase.Callback() {
                    /**
                     * The app's own open-time pass, **uncaught** (B325): the app catches it now (B324), so a
                     * repair bug would be silent there. Here it must fail the test — this is the same pass an
                     * upgraded device runs, on a store the chain just produced.
                     */
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        runSeedRepairs(db, context, at = 1L)
                    }
                },
            )
            .build()
        val failure = runCatching { room.openHelper.writableDatabase }.exceptionOrNull()
        room.close()
        return failure?.message?.lineSequence()?.firstOrNull()
    }

    /**
     * The planted row of every table of the [from] schema, missing after the chain (B318, B325).
     *
     * Every table got one row before the chain, so a step that emptied one would have passed while another's
     * row sat there. The count cannot be compared to one any more: the seeder now adds the whole library on
     * open, so the question is whether **the planted row** survived, by its id where the table has one and by
     * a row at all where it does not.
     */
    private fun missingPlantedRows(name: String, from: Int): List<String> {
        // A table a later step deliberately removes cannot keep a row, and that is the step's point rather
        // than a migration bug (N396 dropped the auto-progression write log). The question is whether a step
        // emptied a table it kept, so the removed table is not planted for that check.
        val removed = if (from < SCHEMA_WITHOUT_WRITE_LOG) setOf("progression_writes") else emptySet()
        val entities = entitiesOf(from).filterNot { it.getString("tableName") in removed }
        return SQLiteDatabase.openDatabase(
            context.getDatabasePath(name).path,
            null,
            SQLiteDatabase.OPEN_READONLY,
        ).use { database ->
            entities.mapNotNull { entity ->
                val table = entity.getString("tableName")
                val fields = entity.getJSONArray("fields")
                val hasId = (0 until fields.length()).any {
                    fields.getJSONObject(it).getString("columnName") == "id"
                }
                val sql = if (hasId) {
                    "SELECT COUNT(*) FROM `$table` WHERE id = ?"
                } else {
                    "SELECT COUNT(*) FROM `$table`"
                }
                val missing = runCatching {
                    database.rawQuery(sql, if (hasId) arrayOf(ROW_ID) else null).use { cursor ->
                        !cursor.moveToFirst() || cursor.getInt(0) == 0
                    }
                }.getOrDefault(true)
                if (missing) table else null
            }
        }
    }

    /**
     * A store at [version], built from that version's exported schema with one row per table.
     *
     * Every NOT NULL column without a default is filled, because the point of the rows is a real
     * upgrade rather than an empty one: a `NOT NULL` added by a rebuild is exactly where a migration
     * that forgot its backfill breaks, and an empty table cannot show it.
     */
    private fun createStore(name: String, version: Int) {
        context.deleteDatabase(name)
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        val database = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            database.beginTransaction()
            entitiesOf(version).forEach { entity -> createTable(database, entity) }
            database.version = version
            database.setTransactionSuccessful()
        } finally {
            database.endTransaction()
            database.close()
        }
    }

    private fun entitiesOf(version: Int): List<JSONObject> {
        val entities = JSONObject(File(repoRoot, "$SCHEMAS/$version.json").readText())
            .getJSONObject("database")
            .getJSONArray("entities")
        return (0 until entities.length()).map { entities.getJSONObject(it) }
    }

    private fun createTable(database: SQLiteDatabase, entity: JSONObject) {
        val table = entity.getString("tableName")
        database.execSQL(entity.getString("createSql").replace(TABLE_PLACEHOLDER, table))
        createIndices(database, entity, table)
        insertOneRow(database, entity)
    }

    private fun createIndices(database: SQLiteDatabase, entity: JSONObject, table: String) {
        val indices = entity.optJSONArray("indices") ?: return
        for (position in 0 until indices.length()) {
            database.execSQL(
                indices.getJSONObject(position)
                    .getString("createSql")
                    .replace(TABLE_PLACEHOLDER, table),
            )
        }
    }

    /** One row, every NOT NULL column filled from the schema's own declaration, so the id is [ROW_ID]. */
    private fun insertOneRow(database: SQLiteDatabase, entity: JSONObject) {
        val table = entity.getString("tableName")
        val columns = mutableListOf<String>()
        val values = mutableListOf<String>()
        val fields = entity.getJSONArray("fields")
        for (index in 0 until fields.length()) {
            val field = fields.getJSONObject(index)
            if (!field.optBoolean("notNull", false) || field.has("defaultValue")) continue
            columns += "`${field.getString("columnName")}`"
            values += literalFor(field)
        }
        if (columns.isEmpty()) {
            database.execSQL("INSERT INTO `$table` DEFAULT VALUES")
        } else {
            database.execSQL(
                "INSERT INTO `$table` (${columns.joinToString(", ")}) " +
                    "VALUES (${values.joinToString(", ")})",
            )
        }
    }

    private fun literalFor(field: JSONObject): String = when (field.optString("affinity", "TEXT")) {
        "INTEGER" -> "1"
        "REAL" -> "1.0"
        "BLOB" -> "X'00'"
        else -> "'$ROW_ID'"
    }

    /** Every table the migrated store holds, read from SQLite rather than assumed from the schema. */
    private fun tableNames(name: String): Set<String> =
        SQLiteDatabase.openDatabase(
            context.getDatabasePath(name).path,
            null,
            SQLiteDatabase.OPEN_READONLY,
        ).use { database ->
            database.rawQuery("SELECT name FROM sqlite_master WHERE type = 'table'", null).use { cursor ->
                buildSet { while (cursor.moveToNext()) add(cursor.getString(0)) }
            }
        }

    private fun versions(): List<Int> =
        File(repoRoot, SCHEMAS)
            .listFiles()
            .orEmpty()
            .filter { it.isFile && it.extension == "json" }
            .map { it.nameWithoutExtension.toInt() }
            .sorted()

    private companion object {
        /**
         * The one exported schema that no release ever created, and why it is not a path to test.
         *
         * Schema 10 was current only while N219 and N220 were in the same unreleased cycle. Its
         * `createAllTables` did not declare the default that `MIGRATION_9_10` adds, so a store created
         * by the v10 code and a store upgraded to it disagreed — B240 records that, and v11 declared
         * both defaults, which is the schema 2.16 shipped. Nothing at 10 left this repository, and
         * editing the shipped 10 → 11 to repair a state nobody has is refused.
         */
        val NEVER_SHIPPED = setOf(10)

        const val LEVELS_QUERY = "SELECT id, severity FROM session_sore_muscles"

        /** N381's mapping: 1–2 low, 3–4 medium, 5–7 high, 8–10 very high. */
        val EXPECTED_LEVELS = mapOf(
            1 to "LOW",
            2 to "LOW",
            3 to "MEDIUM",
            4 to "MEDIUM",
            5 to "HIGH",
            6 to "HIGH",
            7 to "HIGH",
            8 to "VERY_HIGH",
            9 to "VERY_HIGH",
            10 to "VERY_HIGH",
        )

        const val SCHEMAS =
            "app/schemas/com.example.androidapp.data.local.WorkoutDatabase"
        const val TABLE_PLACEHOLDER = "\${TABLE_NAME}"
        const val ROW_ID = "migration-row"

        /** Schema 28 removed the auto-progression write log, so a row planted before it cannot survive (N396). */
        const val SCHEMA_WITHOUT_WRITE_LOG = 28
    }
}
