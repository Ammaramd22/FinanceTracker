package com.techbyte.cashapp

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.techbyte.cashapp.data.local.AppDatabase
import com.techbyte.cashapp.data.local.entity.IncomeEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistenceTest {
    @Test
    fun dataSurvivesDatabaseCloseAndReopen() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            context.deleteDatabase("persist-test.db")

            val first = androidx.room.Room.databaseBuilder(context, AppDatabase::class.java, "persist-test.db")
                .allowMainThreadQueries()
                .build()
            first.incomeDao().insert(
                IncomeEntity(
                    title = "Saved income",
                    amountCents = 12345,
                    dateEpochDay = 20000,
                    note = "keep",
                    status = "RECEIVED"
                )
            )
            first.close()

            val second = androidx.room.Room.databaseBuilder(context, AppDatabase::class.java, "persist-test.db")
                .allowMainThreadQueries()
                .build()
            val rows = second.incomeDao().getAll()
            assertEquals(1, rows.size)
            assertEquals("Saved income", rows.first().title)
            assertEquals(12345, rows.first().amountCents)
            second.close()
            context.deleteDatabase("persist-test.db")
        }
    }
}
