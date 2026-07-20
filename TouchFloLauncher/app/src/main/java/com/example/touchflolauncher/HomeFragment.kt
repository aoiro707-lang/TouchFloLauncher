package com.example.touchflolauncher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val pyLogic = (requireActivity() as MainActivity).pyLogic
        val summary = pyLogic.callAttr("get_home_summary")

        view.findViewById<TextView>(R.id.textClock).text = summary.callAttr("get", "time").toString()
        view.findViewById<TextView>(R.id.textDate).text = summary.callAttr("get", "date").toString()
        view.findViewById<TextView>(R.id.textNextEvent).text = summary.callAttr("get", "next_event").toString()

        val missed = summary.callAttr("get", "missed_calls").toInt()
        view.findViewById<TextView>(R.id.textMissedCalls).text =
            if (missed > 0) "$missed missed call(s)" else "No missed calls"
    }
}
