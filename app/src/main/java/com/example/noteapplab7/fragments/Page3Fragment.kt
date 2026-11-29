package com.example.noteapplab7.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.noteapplab7.models.MyViewModel
import com.example.noteapplab7.R

class Page3Fragment : Fragment() {

    lateinit var viewModel: MyViewModel
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        viewModel = activity?.run {
            ViewModelProvider(this)[MyViewModel::class.java]
        } ?: throw Exception("Invalid Activity")
        val v = inflater.inflate(R.layout.page3_fragment, container, false)
        val notesList = v.findViewById<LinearLayout>(R.id.notesList)
        val notesPlaceholder = v.findViewById<TextView>(R.id.notesPlaceholder)
        val notesObserver = Observer<List<String>> { newNotes ->
            notesList.removeAllViews() // rebuild cards when list updates/changes
            notesPlaceholder.visibility = if (newNotes.isEmpty()) View.VISIBLE else View.GONE
            for (note in newNotes) {
                val split = note.split("|")
                val card = inflater.inflate(R.layout.note_card, notesList, false)
                card.findViewById<TextView>(R.id.noteText).text = split[0]
                card.findViewById<TextView>(R.id.noteDate).text = split[1]
                notesList.addView(card)
            }
        }

        val dateView = v.findViewById<TextView>(R.id.textView)
        val dateObserver = Observer<String> { newDate ->
            //%1$s field is replaced with newDate string in strings.xml
            dateView.text = getString(R.string.dateSelected, newDate)
        }

        viewModel.date.observe(viewLifecycleOwner, dateObserver)
        viewModel.notes.observe(viewLifecycleOwner, notesObserver)
        return v
    }
}