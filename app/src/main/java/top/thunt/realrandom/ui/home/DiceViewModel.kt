package top.thunt.realrandom.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uniffi.realrandom.getRandomU64

class DiceViewModel : ViewModel() {

    data class RollResult(
        val dice: List<Int>,
        val sum: Int,
        val timestamp: Long
    )

    private val _result = MutableLiveData<RollResult>()
    val result: LiveData<RollResult> = _result

    private val _elapsedSeconds = MutableLiveData<Float>()
    val elapsedSeconds: LiveData<Float> = _elapsedSeconds

    private var lastRollTime: Long = System.currentTimeMillis()

    val diceCount: MutableLiveData<Int> = MutableLiveData<Int>()

    init {
        startTimer()
    }

    fun roll() {
        val diceCount = diceCount.value ?: 3;
        if (diceCount <= 0) return
        val now = System.currentTimeMillis()

        if (now < lastRollTime + 25) return
        lastRollTime = now

        val dice = List(diceCount) {
            ((getRandomU64() % 6uL) + 1uL).toInt()
        }
        _result.value = RollResult(
            dice = dice,
            sum = dice.sum(),
            timestamp = now
        )
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (true) {
                val elapsed =
                    (System.currentTimeMillis() - lastRollTime)
                _elapsedSeconds.postValue((elapsed / 100) * 0.1F)
                delay(100)
            }
        }
    }

}