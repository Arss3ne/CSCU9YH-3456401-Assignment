package com.example.noteapplab7.models

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MyViewModel : ViewModel() {
    /* private val _value = MutableLiveData<String>()
    val value: MutableLiveData<String>
        get() = _value */

    // holds the date
    private val _date = MutableLiveData<String>()
    val date: MutableLiveData<String>
        get() = _date

    //  holds the notes
    private val _notes = MutableLiveData<List<String>>()
    val notes: MutableLiveData<List<String>>
        get() = _notes

    // holds toggle for label
    val sortToggle = MutableLiveData<Boolean>().apply {
        value = false
    }

    init {
        _date.value = ""
        _notes.value = emptyList()
        // _value.value = "default"
    }
}