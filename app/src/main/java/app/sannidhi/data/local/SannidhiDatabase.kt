package app.sannidhi.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import app.sannidhi.practice.ChantGroup
import app.sannidhi.practice.FamilyDay
import app.sannidhi.practice.HouseholdDao
import app.sannidhi.practice.Person
import app.sannidhi.practice.PracticeDao
import app.sannidhi.practice.PracticeEntry
import app.sannidhi.practice.Sankalpam

@Database(
    entities = [Sankalpam::class, PracticeEntry::class, Person::class, FamilyDay::class, ChantGroup::class],
    version = 10,
    exportSchema = false,
)
abstract class SannidhiDatabase : RoomDatabase() {
    abstract fun practiceDao(): PracticeDao
    abstract fun householdDao(): HouseholdDao

    companion object {
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sankalpam ADD COLUMN goalNoted INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE person ADD COLUMN age TEXT NOT NULL DEFAULT 'adult'")
                db.execSQL("ALTER TABLE person ADD COLUMN pada INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE person ADD COLUMN tithiNo INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE person ADD COLUMN placeName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE person ADD COLUMN lat REAL NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE person ADD COLUMN lon REAL NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE person ADD COLUMN tz TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE person ADD COLUMN engineVersion TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE person ADD COLUMN sunRashi INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE person ADD COLUMN nearEdge INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE family_day ADD COLUMN time TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS person (id TEXT NOT NULL, name TEXT NOT NULL, relation TEXT NOT NULL, birthDate TEXT NOT NULL, birthTime TEXT NOT NULL, timeKnown INTEGER NOT NULL, placeId TEXT NOT NULL, nakshatra INTEGER NOT NULL, rashi INTEGER NOT NULL, PRIMARY KEY(id))",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS family_day (id TEXT NOT NULL, personId TEXT NOT NULL, kind TEXT NOT NULL, date TEXT NOT NULL, byStar INTEGER NOT NULL, remind TEXT NOT NULL, PRIMARY KEY(id))",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_family_day_personId ON family_day(personId)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS chant_group (id TEXT NOT NULL, sankalpamId TEXT NOT NULL, name TEXT NOT NULL, code TEXT NOT NULL, joinMode TEXT NOT NULL, people INTEGER NOT NULL, displayName TEXT NOT NULL, startDate TEXT NOT NULL, PRIMARY KEY(id))",
                )
            }
        }

        fun create(context: Context): SannidhiDatabase =
            Room.databaseBuilder(context, SannidhiDatabase::class.java, "smaranam.db")
                .addMigrations(MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10)
                .fallbackToDestructiveMigration()
                .build()
    }
}
