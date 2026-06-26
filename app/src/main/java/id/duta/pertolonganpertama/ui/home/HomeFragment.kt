package id.duta.pertolonganpertama.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.navigation.fragment.findNavController
import id.duta.pertolonganpertama.R
import id.duta.pertolonganpertama.data.GuideRepository

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)
        val rvGuides = view.findViewById<RecyclerView>(R.id.rv_guides)
        val cardEmergency = view.findViewById<View>(R.id.card_emergency)

        cardEmergency.setOnClickListener {
            val options = arrayOf("Ambulans (119)", "Polisi (110)", "Pemadam Kebakaran (113)")
            val numbers = arrayOf("119", "110", "113")

            AlertDialog.Builder(requireContext())
                .setTitle("Pilih Nomor Darurat")
                .setItems(options) { dialog, which ->
                    val intent = Intent(Intent.ACTION_DIAL)
                    intent.data = Uri.parse("tel:${numbers[which]}")
                    startActivity(intent)
                }
                .setNegativeButton("Batal", null)
                .show()
        }
        
        rvGuides.layoutManager = LinearLayoutManager(context)
        val adapter = GuideAdapter(GuideRepository.getAllGuides()) { guide ->
            val bundle = Bundle().apply {
                putString("guideId", guide.id)
            }
            findNavController().navigate(R.id.nav_guide_detail, bundle)
        }
        rvGuides.adapter = adapter
        
        return view
    }
}
