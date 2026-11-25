package app.olauncher.monk.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import app.olauncher.helper.SingleLiveEvent
import app.olauncher.monk.data.MorningRoutineRepository
import app.olauncher.monk.model.RoutineSnapshot

class MorningRoutineViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MorningRoutineRepository(application.applicationContext)

    val routine = MutableLiveData<RoutineSnapshot>()
    val completionEvent = SingleLiveEvent<Unit?>()

    fun load() {
        routine.value = repository.snapshot()
    }

    fun toggleItem(itemId: String) {
        val snapshot = repository.toggleItem(itemId)
        routine.value = snapshot
        if (snapshot.isComplete) completionEvent.call()
    }

    fun updateItems(titles: List<String>) {
        routine.value = repository.updateItems(titles)
    }

    fun resetProgress() {
        routine.value = repository.resetProgress()
    }
}
