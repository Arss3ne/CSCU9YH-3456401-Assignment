package com.example.noteapplab7.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CalendarView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.noteapplab7.models.MyViewModel
import com.example.noteapplab7.R
import java.util.Calendar

class Page1Fragment : Fragment() {
    lateinit var viewModel: MyViewModel
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        viewModel = activity?.run {
            ViewModelProvider(this)[MyViewModel::class.java]
        } ?: throw Exception("Invalid Activity")
        val view = inflater.inflate(R.layout.page1_fragment, container, false)
        val calendarView = view.findViewById<CalendarView>(R.id.calendarView)
        // first start up of the app will default to today's date since the date value will be empty
        if (viewModel.date.value.isNullOrEmpty()) {
            val today = Calendar.getInstance()
            viewModel.date.value = formatDate(
                today.get(Calendar.DAY_OF_MONTH), today.get(Calendar.MONTH), today.get(Calendar.YEAR)
            )
        }
        calendarView.setOnDateChangeListener { _, year, month, day -> viewModel.date.value = formatDate(day, month, year) }
        return view
    }

    // turn date data to String (like 06/12/2026). Months start in 0 and ends with 11 due to how coding works
    private fun formatDate(day: Int, month: Int, year: Int): String {
        return String.format("%02d/%02d/%04d", day, month + 1, year)
    }
}