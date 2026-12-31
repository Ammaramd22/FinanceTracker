package com.techbyte.cashapp.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techbyte.cashapp.data.repo.FinanceRepository
import com.techbyte.cashapp.domain.Note
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(private val repository: FinanceRepository) : ViewModel() {
    val notes: StateFlow<List<Note>> = repository.noteFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun save(id: Long, title: String, description: String, createdAt: Long) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val note = Note(
                id = id,
                title = title.trim(),
                description = description.trim(),
                createdAt = if (id == 0L) now else createdAt,
                updatedAt = now
            )
            if (id == 0L) repository.addNote(note) else repository.updateNote(note)
        }
    }

    fun delete(note: Note) {
        viewModelScope.launch { repository.deleteNote(note) }
    }
}
