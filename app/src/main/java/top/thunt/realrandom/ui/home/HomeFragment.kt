package top.thunt.realrandom.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import top.thunt.realrandom.databinding.FragmentHomeBinding
import java.util.Locale




class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // activity 作用域的 ViewModel
    private val diceViewModel: DiceViewModel by activityViewModels()

    private val diceViews = mutableListOf<ImageView>()



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        binding.editDiceCount.addTextChangedListener { editable ->
            diceViewModel.diceCount.value =
                editable?.toString()?.toIntOrNull() ?: 3
        }

        binding.buttonRoll.setOnClickListener {
            diceViewModel.roll()
        }

        diceViewModel.result.observe(viewLifecycleOwner) { result ->
            binding.diceStrip.setDice(result.dice)
            binding.textResult.text = buildString {
                append("\nSum: ")
                append(result.sum)
            }
        }

        diceViewModel.elapsedSeconds.observe(viewLifecycleOwner) { value ->
            binding.textElapsed.text =
                String.format(Locale.US, "Last update: %.1f s", value)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
