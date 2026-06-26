package id.duta.pertolonganpertama.ui.contacts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import id.duta.pertolonganpertama.R
import id.duta.pertolonganpertama.model.Contact

class ContactAdapter(
    private var contacts: List<Contact>,
    private val onCallClick: (Contact) -> Unit,
    private val onDeleteClick: (Contact) -> Unit,
    private val onWhatsappClick: (Contact) -> Unit
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    class ContactViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_name)
        val tvRelation: TextView = view.findViewById(R.id.tv_relation)
        val tvPhone: TextView = view.findViewById(R.id.tv_phone)
        val btnCall: ImageButton = view.findViewById(R.id.btn_call)
        val btnWhatsapp: ImageButton = view.findViewById(R.id.btn_whatsapp)
        val btnDelete: ImageButton = view.findViewById(R.id.btn_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_contact, parent, false)
        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = contacts[position]
        holder.tvName.text = contact.name
        holder.tvRelation.text = contact.relation
        holder.tvPhone.text = contact.phone
        
        holder.btnCall.setOnClickListener { onCallClick(contact) }
        holder.btnWhatsapp.setOnClickListener { onWhatsappClick(contact) }
        holder.btnDelete.setOnClickListener { onDeleteClick(contact) }
    }

    override fun getItemCount() = contacts.size
    
    fun updateData(newContacts: List<Contact>) {
        contacts = newContacts
        notifyDataSetChanged()
    }
}
