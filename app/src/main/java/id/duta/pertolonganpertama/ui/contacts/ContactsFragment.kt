package id.duta.pertolonganpertama.ui.contacts

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.widget.EditText
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import id.duta.pertolonganpertama.R
import id.duta.pertolonganpertama.model.Contact
import id.duta.pertolonganpertama.util.StorageUtil

class ContactsFragment : Fragment() {

    private lateinit var storageUtil: StorageUtil
    private lateinit var adapter: ContactAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_contacts, container, false)
        storageUtil = StorageUtil(requireContext())
        
        val rvContacts = view.findViewById<RecyclerView>(R.id.rv_contacts)
        val btnAddContact = view.findViewById<FloatingActionButton>(R.id.btn_add_contact)
        
        rvContacts.layoutManager = LinearLayoutManager(context)
        
        adapter = ContactAdapter(storageUtil.getContacts(), { contact ->
            // Call
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:${contact.phone}")
            startActivity(intent)
        }, { contact ->
            // Delete
            val contacts = storageUtil.getContacts().toMutableList()
            contacts.removeAll { it.id == contact.id }
            storageUtil.saveContacts(contacts)
            adapter.updateData(contacts)
        }, { contact ->
            // WhatsApp
            var phone = contact.phone.replace(Regex("[^0-9+]"), "")
            if (phone.startsWith("0")) {
                phone = "62" + phone.substring(1)
            }
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("https://api.whatsapp.com/send?phone=$phone")
            intent.setPackage("com.whatsapp")
            try {
                startActivity(intent)
            } catch (e: Exception) {
                // WhatsApp not installed
                intent.setPackage(null)
                startActivity(intent)
            }
        })
        rvContacts.adapter = adapter
        
        btnAddContact.setOnClickListener {
            showAddContactDialog()
        }
        
        return view
    }
    
    private fun showAddContactDialog() {
        val context = requireContext()
        val layout = LinearLayout(context)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)
        
        val etName = EditText(context).apply { hint = getString(R.string.name_hint) }
        val etPhone = EditText(context).apply { hint = getString(R.string.phone_hint) }
        val etRelation = EditText(context).apply { hint = getString(R.string.relation_hint) }
        
        layout.addView(etName)
        layout.addView(etPhone)
        layout.addView(etRelation)
        
        AlertDialog.Builder(context)
            .setTitle(R.string.add_contact)
            .setView(layout)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = etName.text.toString()
                val phone = etPhone.text.toString()
                val relation = etRelation.text.toString()
                if (name.isNotBlank() && phone.isNotBlank()) {
                    val newContact = Contact(name = name, phone = phone, relation = relation)
                    val contacts = storageUtil.getContacts().toMutableList()
                    contacts.add(newContact)
                    storageUtil.saveContacts(contacts)
                    adapter.updateData(contacts)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
