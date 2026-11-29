package com.example.noteapplab7.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.noteapplab7.models.MyViewModel
import com.example.noteapplab7.R

class Page2Fragment : Fragment() {
    lateinit var viewModel: MyViewModel
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        viewModel = activity?.run { ViewModelProvider(this)[MyViewModel::class.java]
        } ?: throw Exception("Invalid Activity")
        val v = inflater.inflate(R.layout.page2_fragment, container, false)
        val dateView = v.findViewById<TextView>(R.id.textView)

        val titleInput = v.findViewById<EditText>(R.id.editTitle)
        val noteInput = v.findViewById<EditText>(R.id.editValue)

        val clearBtn = v.findViewById<Button>(R.id.clearBtn)
        val saveBtn = v.findViewById<Button>(R.id.saveBtn)

        val dateObserver = Observer<String> { newDate ->
            //%1$s field is replaced with newDate string in strings.xml
            dateView.text = getString(R.string.dateSelected, newDate)
        }

        // says in the tin. clear it
        clearBtn.setOnClickListener {
            noteInput.setText("")
            titleInput.setText("")
        }

        // says in the tin to save the notes and pass it to Frag 3
        saveBtn.setOnClickListener {
            val text = noteInput.text.toString()
            val titleIn = titleInput.text.toString()
            val title = if(titleIn.isBlank()) "Note" else titleIn
            if (text.isNotBlank()) { // does not accept empty/space only text
                val entry ="$title| $text| Date saved: ${viewModel.date.value}" // text + chosen date
                viewModel.notes.value = (viewModel.notes.value ?: emptyList()) + entry
                noteInput.setText("") // prep for new inputs
                titleInput.setText("") // prep for new inputs
            }
        }

        viewModel.date.observe(viewLifecycleOwner, dateObserver)
        return v;
    }
}