package com.projectOne.grayMattox

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BlockListAdapter(
    private val apps: List<AppInfo>,
    private val onToggle: (AppInfo, Boolean) -> Unit
) : RecyclerView.Adapter<BlockListAdapter.ViewHolder>() {

    private val blockedPackages = mutableSetOf<String>()

    @SuppressLint("NotifyDataSetChanged")
    fun setBlockedPackages(packages: Set<String>) {
        blockedPackages.clear()
        blockedPackages.addAll(packages)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivAppIcon)
        val tvName: TextView = view.findViewById(R.id.tvAppName)
        val cbBlocked: CheckBox = view.findViewById(R.id.cbBlocked)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app_block, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val app = apps[position]
        holder.ivIcon.setImageDrawable(app.icon)
        holder.tvName.text = app.appName

        holder.cbBlocked.setOnCheckedChangeListener(null)
        holder.cbBlocked.isChecked = blockedPackages.contains(app.packageName)

        holder.cbBlocked.setOnCheckedChangeListener { _, isChecked ->
            onToggle(app, isChecked)
        }
    }

    override fun getItemCount() = apps.size
}