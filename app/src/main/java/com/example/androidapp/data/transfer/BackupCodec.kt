package com.example.androidapp.data.transfer

import com.example.androidapp.domain.InvalidInputException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement

/**
 * Reads and writes the backup file (ROADMAP P1.12).
 *
 * Pure: it takes and returns strings, so the format is covered by fast JVM tests
 * and the file IO stays in the UI layer where the Storage Access Framework lives.
 */
object BackupCodec {

    /**
     * The version this build writes, and the newest it will read.
     *
     * Bump it whenever a [BackupFile] field changes **meaning** or a newer file could otherwise carry
     * data an older build cannot represent, so that build refuses the file rather than silently
     * dropping what it does not understand. Adding a field does not need a bump — an unknown key is
     * ignored and the field is simply absent — and neither does *removing* one: the value is not in
     * the file at all, so an older build's default for it is the truth rather than a loss. N64 added
     * `weightUnit` and N73 removed the two prescription collections on exactly those grounds.
     *
     * **N75 was the first change that needed it.** It added enum *values* — `LATS`, `UPPER_BACK`,
     * `LOWER_BACK`, `ADDUCTORS` — which an older build cannot represent, so this moved to 2. What the
     * bump could not do on its own was deliver its own message: the version used to be read out of the
     * *decoded* document, and the decoder threw on the very enum name the bump exists for, so a newer
     * file was reported as corrupt. [gatedDocument] reads the version before the body now (B62).
     *
     * **N95 moved it to 3.** A library row carries `rowKind` and `parentId`, and `RowKind.CATEGORY` is a
     * value a build without the field cannot represent: that build would accept the file, drop both keys,
     * and turn every head into a loggable lift — flattening every family instead of refusing the file as
     * newer. Adding the two fields is exactly the case the paragraph above excludes (a plain addition), but
     * the *meaning* of a movement row is what changed when a second value appeared (B90).
     *
     * **2.0 moved it to 4 and set the floor there** (ROADMAP N103, N104). A row's taxonomy is nullable
     * now — a row states what it knows and inherits the rest — so the meaning of a present value changed
     * again, and the four retired pattern names are gone from the enum. [MINIMUM_SCHEMA_VERSION] equals
     * it because 2.0 reads exactly the one shape it writes: a 1.x file is refused *before* the decoder
     * rather than decoded into a model that no longer matches it.
     *
     * **N113 moves it to 5 and the floor with it.** A measurement is one of two records now and may
     * carry **no weight at all** — a soreness-only morning is a real entry — so a field that used to be
     * required became absent, which is a change of meaning rather than an addition: a 2.x build must
     * refuse the file rather than read a missing weight as zero. The floor moves for N104's reason,
     * which is that this build reads exactly the one shape it writes.
     *
     * **N174 moves it to 6 and leaves the floor at 5** (N185's ruling). A program carries a kind, and
     * a build that does not know the name would read a sequence as a weekly program and repeat the
     * block forever — a wrong meaning, which is what the ceiling is for. The floor does not move for
     * the opposite reason: a v5 file says every one of its programs is weekly, and they all are, so
     * this build still reads it and every older backup keeps working.
     *
     * **N220 moves it to 7 and leaves the floor at 5** (B253). A hold is a set with **no reps**: it is
     * written as `reps = 0` beside a `durationSeconds` an older build has never heard of, so that build
     * would import a hold as a zero-rep counted set — a row its own screens call invalid, and one its
     * editor clamps to a single rep on the next save. That is data an older build cannot represent, which
     * is what this ceiling is for. The floor does not move: a v6 file simply has no holds, so this build
     * reads every older backup.
     *
     * **N242 moves it to 8 and leaves the floor at 5** (B326). A **plan** can prescribe a hold now, as
     * `targetDurationSeconds` on a template set. A v7 build has never heard of the field, so it would accept
     * the file, drop it and read the hold as a counted set with no reps — the same wrong meaning, one
     * level up. The floor does not move: a v7 file has no plan hold, so this build reads every older backup.
     * The helper's own writer stays at the floor (B288): its backups are meant for every supported build.
     *
     * **N292 moves it to 9 and leaves the floor at 5.** A program's days can now name a phase week, and a
     * v8 build would accept the file, drop the field and read every authored week as one repeating week —
     * scheduling days it should not, which is the same wrong meaning as N174's kind. The floor does not
     * move: a v8 file has no phase weeks, so this build reads every older backup and every helper-written
     * file exactly as before.
     *
     * **N329 moves it to 10 and leaves the floor at 5.** A set can now be a **failed attempt**, a role name
     * an older build has never heard. Its decoder would throw on that name and report a valid file as
     * corrupt — the gate runs before the decoder for exactly this reason, and it can only name the version.
     * The floor does not move: a v9 file has no failed attempt, so this build reads every older backup.
     *
     * **N381 moves it to 11 and leaves the floor at 5.** The three ratings are four named levels now, and a
     * v10 build would accept the file, ignore the level it has never heard of and read the rating's old
     * `score` key — which a current file writes as null — as **no rating at all**, silently emptying the
     * lifter's soreness, joint pain and muscle feel. The gate runs before the decoder, so it names the
     * version instead. The floor does not move: a v10 file states a 1–10 score, which this build maps
     * through [com.example.androidapp.domain.model.levelFromTenPointScore].
     *
     * **A partial-reps set moves it to 12 and leaves the floor at 5** (no roadmap id). A set can now carry
     * the role `PARTIAL`, a name a v11 build has never heard. Its decoder would throw on that name and
     * report a valid file as corrupt, which is N329's case again; the gate runs before the decoder so the
     * file is refused by version instead. The floor does not move: a v11 file has no partial set, so this
     * build reads every older backup.
     */
    const val CURRENT_SCHEMA_VERSION = 12

    /** The oldest file this build reads: a shape whose meaning is still this one (ROADMAP N104, N185). */
    const val MINIMUM_SCHEMA_VERSION = 5

    /**
     * The value-limit rules current files are written under (B374).
     *
     * B359's body/tape ceilings and B342's validator assumed every writer enforced them; older files can
     * contain a 183% body fat, a 9999 cm tape or an over-long rest because their writer allowed it. This
     * field distinguishes an old file (0, restored as-is with a preview notice) from a current one (strict).
     * It is additive and defaulted, so it does not move [CURRENT_SCHEMA_VERSION] and an older build simply
     * ignores the key.
     */
    const val CURRENT_LIMITS_VERSION = 1

    private val json = Json {
        prettyPrint = true
        // A file from a newer app may carry fields this build has never heard of.
        // Ignoring them is only safe because schemaVersion is checked first.
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(file: BackupFile): String = json.encodeToString(file)

    /**
     * Parses [text], or throws [InvalidInputException] with a message worth showing.
     *
     * The version gate is explicit rather than best-effort, and it runs **before** the body is
     * decoded: a file from a newer app may hold data this build cannot represent, and an unknown enum
     * name makes the decoder throw — so a gate behind the decoder would answer "corrupt" to a file
     * whose only fault is being new (B62).
     */
    fun decode(text: String): BackupFile {
        val element = gatedDocument(
            text = text,
            field = "schemaVersion",
            currentVersion = CURRENT_SCHEMA_VERSION,
            noun = "backup",
            minimumVersion = MINIMUM_SCHEMA_VERSION,
        )
        return try {
            json.decodeFromJsonElement<BackupFile>(element)
        } catch (malformed: SerializationException) {
            // A known version whose body this build cannot read is the corrupt case, and says so.
            throw InvalidInputException("That does not look like a backup file.", malformed)
        }
    }
}
