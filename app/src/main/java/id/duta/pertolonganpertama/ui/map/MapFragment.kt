package id.duta.pertolonganpertama.ui.map

import android.os.Bundle
import android.preference.PreferenceManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import id.duta.pertolonganpertama.R
import android.content.Intent
import android.net.Uri
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.widget.Toast

class MapFragment : Fragment() {

    private lateinit var map: MapView
    private var myLocationOverlay: MyLocationNewOverlay? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val context = requireContext()
        Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context))
        
        val view = inflater.inflate(R.layout.fragment_map, container, false)
        map = view.findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        
        val mapController = map.controller
        mapController.setZoom(15.0)

        // Request permissions and setup location
        setupLocationOverlay()

        val fabShare = view.findViewById<View>(R.id.fab_share_location)
        fabShare.setOnClickListener {
            shareLocationWhatsApp()
        }

        return view
    }

    private fun shareLocationWhatsApp() {
        val location = myLocationOverlay?.myLocation
        if (location != null) {
            val latitude = location.latitude
            val longitude = location.longitude
            val url = "https://maps.google.com/?q=$latitude,$longitude"
            val message = "Tolong! Ini lokasi darurat saya sekarang:\n$url"

            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_TEXT, message)
            intent.setPackage("com.whatsapp")
            
            try {
                startActivity(intent)
            } catch (e: Exception) {
                // If WhatsApp is not installed, fallback to generic share
                intent.setPackage(null)
                startActivity(Intent.createChooser(intent, "Bagikan Lokasi Darurat"))
            }
        } else {
            Toast.makeText(context, "Mencari lokasi saat ini... Mohon tunggu sebentar.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupLocationOverlay() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation()
        } else {
            requestPermissionLauncher.launch(permissions)
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || 
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
                enableMyLocation()
            } else {
                Toast.makeText(context, "Izin lokasi ditolak, menggunakan lokasi default", Toast.LENGTH_SHORT).show()
                map.controller.setCenter(GeoPoint(-6.2088, 106.8456)) // Default point (Jakarta)
            }
        }

    private fun enableMyLocation() {
        val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), map)
        this.myLocationOverlay = locationOverlay
        locationOverlay.enableMyLocation()
        locationOverlay.enableFollowLocation()
        map.overlays.add(locationOverlay)

        // Move to current location once we have the first fix
        locationOverlay.runOnFirstFix {
            activity?.runOnUiThread {
                map.controller.animateTo(locationOverlay.myLocation)
                map.controller.setZoom(17.0)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }
}
