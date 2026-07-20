package com.example.touchflolauncher

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.chaquo.python.PyObject
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {

    lateinit var pyLogic: PyObject
        private set

    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout

    private val tabTitles = listOf("Home", "People", "Programs", "Weather")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Start the embedded Python interpreter once per process.
        if (!Python.isStarted()) {
            Python.start(AndroidPlatform(this))
        }
        pyLogic = Python.getInstance().getModule("launcher_logic")

        viewPager = findViewById(R.id.viewPager)
        tabLayout = findViewById(R.id.tabLayout)

        viewPager.adapter = TabPagerAdapter(this)

        // Bottom tab bar acts as the swipeable "tab strip" (TouchFLO-style
        // bottom navigation): swiping the ViewPager or tapping a tab moves
        // between panes.
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()
    }
}
