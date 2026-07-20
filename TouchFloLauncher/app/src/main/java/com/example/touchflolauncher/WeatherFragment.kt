package com.example.touchflolauncher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

data class WeatherEntry(val city: String, val condition: String)

class WeatherAdapter(private val entries: List<WeatherEntry>) :
    RecyclerView.Adapter<WeatherAdapter.WeatherViewHolder>() {

    class WeatherViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val city: TextView = view.findViewById(R.id.textWeatherCity)
        val condition: TextView = view.findViewById(R.id.textWeatherCondition)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeatherViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_weather, parent, false)
        return WeatherViewHolder(view)
    }

    override fun onBindViewHolder(holder: WeatherViewHolder, position: Int) {
        holder.city.text = entries[position].city
        holder.condition.text = entries[position].condition
    }

    override fun getItemCount(): Int = entries.size
}

class WeatherFragment : Fragment(R.layout.fragment_weather) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerWeather)
        recycler.layoutManager = LinearLayoutManager(requireContext())

        val pyLogic = (requireActivity() as MainActivity).pyLogic
        // Swap in real city names / a location picker later; this list
        // maps 1:1 to the "up to 10 cities" style forecast list.
        val cities = listOf("Ho Chi Minh City")
        val weatherData = pyLogic.callAttr("get_weather_stub", cities)

        val entries = mutableListOf<WeatherEntry>()
        for (item in weatherData.asList()) {
            val city = item.callAttr("get", "city").toString()
            val condition = item.callAttr("get", "condition").toString()
            entries.add(WeatherEntry(city, condition))
        }

        recycler.adapter = WeatherAdapter(entries)
    }
}
