package com.aumomobile.app.journalentry

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels

class JournalEntryActivity : ComponentActivity() {
    companion object {
        const val EXTRA_ENTRY_ID = "extra_entry_id"
    }

    private val viewModel: JournalEntryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val entryId = intent.getIntExtra(EXTRA_ENTRY_ID, -1).takeIf { it != -1 }
        viewModel.initFor(entryId)

        setContent {
            JournalEntryRoute(viewModel = viewModel, entryId = entryId, onFinish = { finish() })
        }
    }
}
