package com.example.noteapplab7.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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

        val delAll = v.findViewById<Button>(R.id.delAllBtn)
        val sortToggle = v.findViewById<Button>(R.id.sortBtn)

        val notesObserver = Observer<List<String>> { newNotes ->
            notesList.removeAllViews() // rebuild cards when list updates/changes
            notesPlaceholder.visibility = if (newNotes.isEmpty()) View.VISIBLE else View.GONE
            for (index in newNotes.indices) { // index instead of note since index to detect what pos the note is in the list
                val split = newNotes[index].split("|")
                val card = inflater.inflate(R.layout.note_card, notesList, false)
                card.findViewById<TextView>(R.id.noteTitle).text = split[0]
                card.findViewById<TextView>(R.id.noteText).text = split[1]
                card.findViewById<TextView>(R.id.noteDate).text = split[2]

                // hold down card to delete note
                card.setOnLongClickListener {
                    confirmDelete(index) // what note is checked?
                    true // long press handled
                }
                notesList.addView(card)
            }
        }

        // says in the tin. Delete all entries.
        delAll.setOnClickListener {
            // check if there IS notes to delete
            if ((viewModel.notes.value ?: emptyList()).isEmpty()) {
                Toast.makeText(requireContext(), "There are no notes to delete.", Toast.LENGTH_SHORT).show()
            } else {
                confirmDeleteAll()
            }
        }

        // method to rewrite the text on the sort by newest/oldest button
        fun refreshLabel() {
            sortToggle.text = if (viewModel.sortToggle.value == true) "Sort by Oldest" else "Sort by Newest"
        }

        // says in the tin. Sorts all note entries by oldest/newest
        sortToggle.setOnClickListener {
            viewModel.notes.value = (viewModel.notes.value ?: emptyList()).reversed()
            viewModel.sortToggle.value = !(viewModel.sortToggle.value ?: false)
            refreshLabel()
        }

        // call it initially to make sure it is set to the right label
        refreshLabel()
        viewModel.notes.observe(viewLifecycleOwner, notesObserver)
        return v
    }

    // method to delete a note entry
    private fun confirmDelete(index: Int) {
        AlertDialog.Builder(requireContext()).setTitle("Delete this note?").setMessage("This will permanently erase the note from your saved file.")
            .setNegativeButton("Cancel", null) // close dialog
            .setPositiveButton("Delete") { _, _ ->
                // copy current list, remove this note, set it back as new list. triggers redraw here and MainActivity
                val update = (viewModel.notes.value ?: emptyList()).toMutableList()
                if (index < update.size) {
                    update.removeAt(index) // target specifically that slot in the list
                    viewModel.notes.value = update
                }
            }
            .show()
    }

    // method to delete all note entries
    private fun confirmDeleteAll() {
        AlertDialog.Builder(requireContext()).setTitle("Delete all stored notes?").setMessage("This will permanently erase all stored notes from your saved file.")
            .setNegativeButton("Cancel", null) // close dialog
            .setPositiveButton("Delete All") { _, _ ->
                viewModel.notes.value = emptyList()
            }
            .show()
    }
}