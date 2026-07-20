package com.example.touchflolauncher

import android.database.Cursor
import android.os.Bundle
import android.provider.ContactsContract
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

data class Contact(val name: String)

class ContactAdapter(private val contacts: List<Contact>) :
    RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    class ContactViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameView: android.widget.TextView = view.findViewById(R.id.textContactName)
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ContactViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)
        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        holder.nameView.text = contacts[position].name
    }

    override fun getItemCount(): Int = contacts.size
}

class PeopleFragment : Fragment(R.layout.fragment_people) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerContacts)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = ContactAdapter(loadContacts())
    }

    /**
     * Reads device contacts via ContactsContract.
     * Requires android.permission.READ_CONTACTS to be requested at runtime
     * (Android 6.0+) before this returns real data; falls back to an empty
     * list otherwise so the tab still renders.
     */
    private fun loadContacts(): List<Contact> {
        val contacts = mutableListOf<Contact>()
        val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
            requireContext(), android.Manifest.permission.READ_CONTACTS
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (!hasPermission) return contacts

        val cursor: Cursor? = requireContext().contentResolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            arrayOf(ContactsContract.Contacts.DISPLAY_NAME),
            null, null,
            "${ContactsContract.Contacts.DISPLAY_NAME} ASC"
        )
        cursor?.use {
            val nameIndex = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
            while (it.moveToNext()) {
                if (nameIndex >= 0) contacts.add(Contact(it.getString(nameIndex)))
            }
        }
        return contacts
    }
}
