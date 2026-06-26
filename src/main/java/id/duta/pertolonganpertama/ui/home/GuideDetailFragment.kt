package id.duta.pertolonganpertama.ui.home

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.floatingactionbutton.FloatingActionButton
import id.duta.pertolonganpertama.R
import id.duta.pertolonganpertama.data.GuideRepository
import java.util.Locale

class GuideDetailFragment : Fragment(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false
    private var isSpeaking = false
    private var fullTextToRead = ""

    private lateinit var fabTts: FloatingActionButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_guide_detail, container, false)
        
        val tvTitle = view.findViewById<TextView>(R.id.tv_detail_title)
        val tvCategory = view.findViewById<TextView>(R.id.tv_detail_category)
        val tvSteps = view.findViewById<TextView>(R.id.tv_detail_steps)
        val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
        fabTts = view.findViewById(R.id.fab_tts)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        
        val guideId = arguments?.getString("guideId") ?: return view
        val guide = GuideRepository.getGuideById(guideId)
        
        if (guide != null) {
            tvTitle.text = guide.title
            tvCategory.text = "Kategori: ${guide.category}"
            
            val stepsText = StringBuilder()
            val ttsText = StringBuilder()
            
            ttsText.append("Panduan untuk ${guide.title}. ")
            
            guide.steps.forEachIndexed { index, step ->
                stepsText.append("${index + 1}. $step\n\n")
                ttsText.append("Langkah ${index + 1}: $step. ")
            }
            
            tvSteps.text = stepsText.toString()
            fullTextToRead = ttsText.toString()
        }

        // Initialize TTS
        tts = TextToSpeech(requireContext(), this)

        fabTts.setOnClickListener {
            if (!isTtsInitialized) {
                Toast.makeText(context, "Text to Speech belum siap", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isSpeaking) {
                tts?.stop()
                isSpeaking = false
                fabTts.setImageResource(R.drawable.ic_volume_up)
            } else {
                tts?.speak(fullTextToRead, TextToSpeech.QUEUE_FLUSH, null, "GuideTTS")
                isSpeaking = true
                fabTts.setImageResource(R.drawable.ic_pause)
            }
        }
        
        return view
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("id", "ID"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "Bahasa Indonesia tidak didukung atau data hilang")
                Toast.makeText(context, "Bahasa Indonesia tidak didukung oleh TTS di perangkat ini", Toast.LENGTH_LONG).show()
            } else {
                isTtsInitialized = true
            }
        } else {
            Log.e("TTS", "Inisialisasi gagal")
        }
    }

    override fun onDestroyView() {
        if (tts != null) {
            tts?.stop()
            tts?.shutdown()
        }
        super.onDestroyView()
    }
}
