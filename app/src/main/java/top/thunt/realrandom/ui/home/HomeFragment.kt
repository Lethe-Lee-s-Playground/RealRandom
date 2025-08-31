package top.thunt.realrandom.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import top.thunt.realrandom.databinding.FragmentHomeBinding
import uniffi.realrandom.reverseInteger
import uniffi.realrandom.reverseString


class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val homeViewModel =
            ViewModelProvider(this)[HomeViewModel::class.java]

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val textView: TextView = binding.textHome

        val local = java.util.Locale.ROOT

        homeViewModel.text.observe(viewLifecycleOwner) {
            String.format( local,"Name: %s, Age: %d", reverseString("Lethe Lee"), reverseInteger(33889))
                .also { textView.text = it }
        }
        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}