package id.duta.pertolonganpertama.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import id.duta.pertolonganpertama.R
import id.duta.pertolonganpertama.model.Guide

class GuideAdapter(private var guides: List<Guide>, private val onClick: (Guide) -> Unit) :
    RecyclerView.Adapter<GuideAdapter.GuideViewHolder>() {

    class GuideViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tv_title)
        val tvCategory: TextView = view.findViewById(R.id.tv_category)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuideViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_guide, parent, false)
        return GuideViewHolder(view)
    }

    override fun onBindViewHolder(holder: GuideViewHolder, position: Int) {
        val guide = guides[position]
        holder.tvTitle.text = guide.title
        holder.tvCategory.text = guide.category
        holder.itemView.setOnClickListener { onClick(guide) }
    }

    override fun getItemCount() = guides.size
    
    fun updateData(newGuides: List<Guide>) {
        guides = newGuides
        notifyDataSetChanged()
    }
}
