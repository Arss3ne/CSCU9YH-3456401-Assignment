package com.example.noteapplab7

import android.content.Context
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.example.noteapplab7.models.PageAdapter
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.example.noteapplab7.models.MyViewModel

class MainActivity : AppCompatActivity() {

    // kotlin equivalent to FINAL variables in java
    companion object {
        private const val PREFS_NAME = "com.example.noteapplab7.NOTES"
        private const val KEY_COUNT = "noteCount" // should be self-explanatory but this counts the total amount of notes
        private const val KEY_NOTE = "note_" // prefix
    }

    // save list of notes to shared pref
    private fun saveNotes(notes: List<String>) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        editor.clear() // get rid of old keys, also clears deleted notes
        editor.putInt(KEY_COUNT, notes.size)
        for (i in notes.indices) {
            editor.putString(KEY_NOTE + i, notes[i]) // one key per note so like note_0, note_1
        }
        editor.apply() // update in memory copy and writes to disk
    }

    // read notes back, repeated per note
    private fun loadNotes(): List<String> {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val count = prefs.getInt(KEY_COUNT, 0) // 0 if nothing is saved yet
        val notes = mutableListOf<String>()
        for (i in 0 until count) {
            val note = prefs.getString(KEY_NOTE + i, null)
            if (note != null) {
                notes.add(note)
            }
        }
        return notes
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_linear)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // loads notes IF there are stored notes
        val viewModel = ViewModelProvider(this)[MyViewModel::class.java]
        viewModel.notes.value = loadNotes()

        val saveObserver = Observer<List<String>> { newNotes ->
            saveNotes(newNotes)
        }

        val tabLayout = findViewById<TabLayout>(R.id.tab_layout)
        tabLayout.tabGravity = TabLayout.GRAVITY_FILL

        val viewPager = findViewById<ViewPager2>(R.id.pager)
        val adapter = PageAdapter(this, 3)
        viewPager.setAdapter(adapter)
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> getString(R.string.tab1)
                1 -> getString(R.string.tab2)
                else -> getString(R.string.tab3)
            }
        }.attach()

        viewModel.notes.observe(this, saveObserver)

        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}