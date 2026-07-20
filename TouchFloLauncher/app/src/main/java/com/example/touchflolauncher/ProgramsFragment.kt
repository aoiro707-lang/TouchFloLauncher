package com.example.touchflolauncher

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.chaquo.python.PyObject

data class AppEntry(val label: String, val packageName: String, val icon: Drawable?)

class AppGridAdapter(
    private val apps: List<AppEntry>,
    private val onClick: (AppEntry) -> Unit
) : RecyclerView.Adapter<AppGridAdapter.AppViewHolder>() {

    class AppViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.imageAppIcon)
        val label: TextView = view.findViewById(R.id.textAppLabel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app, parent, false)
        return AppViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        val entry = apps[position]
        holder.label.text = entry.label
        holder.icon.setImageDrawable(entry.icon)
        holder.itemView.setOnClickListener { onClick(entry) }
    }

    override fun getItemCount(): Int = apps.size
}

class ProgramsFragment : Fragment(R.layout.fragment_programs) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerApps)
        // 4 columns mirrors a compact touch-friendly grid similar to the
        // TouchFLO 3D "Programs" tab.
        recycler.layoutManager = GridLayoutManager(requireContext(), 4)

        val pyLogic = (requireActivity() as MainActivity).pyLogic
        val apps = loadInstalledApps(pyLogic)

        recycler.adapter = AppGridAdapter(apps) { entry ->
            val launchIntent = requireContext().packageManager
                .getLaunchIntentForPackage(entry.packageName)
            launchIntent?.let { startActivity(it) }
        }
    }

    private fun loadInstalledApps(pyLogic: PyObject): List<AppEntry> {
        val pm = requireContext().packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)

        // Hand each (label, package) pair to Python for formatting, then
        // let Python sort the whole list alphabetically.
        val rawEntries = resolveInfos.map { ri ->
            val label = ri.loadLabel(pm).toString()
            val pkg = ri.activityInfo.packageName
            Triple(label, pkg, ri.loadIcon(pm))
        }

        val formatted = rawEntries.map { (label, pkg, _) ->
            pyLogic.callAttr("format_app_entry", label, pkg)
        }
        val sorted = pyLogic.callAttr("sort_apps", formatted)

        val iconLookup = rawEntries.associate { (_, pkg, icon) -> pkg to icon }

        val result = mutableListOf<AppEntry>()
        val sortedList = sorted.asList()
        for (item in sortedList) {
            val label = item.callAttr("get", "label").toString()
            val pkg = item.callAttr("get", "package").toString()
            result.add(AppEntry(label, pkg, iconLookup[pkg]))
        }
        return result
    }
}
