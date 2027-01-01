package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.local.AppDatabase
import com.example.data.local.PrivateStorage
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class StorageTest {
    @Test fun keystoreBindsCiphertextToItsOwner() {
        val first = PrivateStorage.seal("address", "account-a")
        assertNotEquals(first, PrivateStorage.seal("address", "account-a"))
        assertEquals("address", PrivateStorage.open(first, "account-a"))
        assertTrue(runCatching { PrivateStorage.open(first, "account-b") }.isFailure)
    }

    @Test fun migrationPreservesLegacyRowsWithoutRestoringUnverifiedSessions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "test-" + UUID.randomUUID()
        try {
            context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
                db.execSQL("CREATE TABLE cached_users(id TEXT PRIMARY KEY, role TEXT)")
                db.execSQL("CREATE TABLE cached_user_addresses(id TEXT PRIMARY KEY, user_id TEXT, area TEXT)")
                db.execSQL("INSERT INTO cached_users VALUES('demo','ADMIN')")
                db.execSQL("INSERT INTO cached_user_addresses VALUES('one','demo','Farmgate')")
                db.version = 1
            }
            val room = Room.databaseBuilder(context, AppDatabase::class.java, name)
                .addMigrations(AppDatabase.migration).build()
            try {
                room.openHelper.writableDatabase.query("SELECT * FROM address_cache").use { rows ->
                    assertEquals(2, rows.count)
                    while (rows.moveToNext()) {
                        val owner = rows.getString(rows.getColumnIndexOrThrow("owner"))
                        val id = rows.getString(rows.getColumnIndexOrThrow("id"))
                        val encrypted = rows.getString(rows.getColumnIndexOrThrow("ciphertext"))
                        assertTrue(owner.startsWith("legacy:"))
                        assertEquals(0L, rows.getLong(rows.getColumnIndexOrThrow("fetched")))
                        assertFalse(encrypted.contains("Farmgate"))
                        assertTrue(PrivateStorage.open(encrypted, "$owner:$id").contains("demo"))
                    }
                }
            } finally {
                room.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
