package id.duta.pertolonganpertama.ui.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.navigation.fragment.findNavController
import id.duta.pertolonganpertama.R
import id.duta.pertolonganpertama.data.GuideRepository
import id.duta.pertolonganpertama.ui.home.GuideAdapter
import id.duta.pertolonganpertama.util.StorageUtil

class SearchFragment : Fragment() {
    private lateinit var storageUtil: StorageUtil
    
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)
        storageUtil = StorageUtil(requireContext())
        
        val etSearch = view.findViewById<EditText>(R.id.et_search)
        val rvResults = view.findViewById<RecyclerView>(R.id.rv_search_results)
        val tvHistoryLabel = view.findViewById<TextView>(R.id.tv_history_label)
        
        rvResults.layoutManager = LinearLayoutManager(context)
        
        val adapter = GuideAdapter(emptyList()) { guide ->
            storageUtil.addSearchRecord(guide.title)
            val bundle = Bundle().apply {
                putString("guideId", guide.id)
            }
            findNavController().navigate(R.id.nav_guide_detail, bundle)
        }
        rvResults.adapter = adapter
        
        // Tampilkan riwayat awal
        fun showHistory() {
            val history = storageUtil.getSearchHistory()
            tvHistoryLabel.text = "Riwayat Pencarian"
            val historyGuides = history.mapNotNull { 
                GuideRepository.searchGuides(it.query).firstOrNull() 
            }
            adapter.updateData(historyGuides)
        }

        showHistory()
        
        // Real-time search saat mengetik
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.trim() ?: ""
                if (query.isBlank()) {
                    showHistory()
                } else {
                    tvHistoryLabel.text = "Hasil Pencarian"
                    val results = GuideRepository.searchGuides(query)
                    adapter.updateData(results)
                }
            }
        })
        
        // Cari saat tekan tombol Search di keyboard
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = etSearch.text.toString().trim()
                if (query.isNotBlank()) {
                    storageUtil.addSearchRecord(query)
                    tvHistoryLabel.text = "Hasil Pencarian"
                    adapter.updateData(GuideRepository.searchGuides(query))
                }
                true
            } else false
        }
        
        return view
    }
}
