package com.example.myapplication.classes

import com.google.firebase.firestore.Exclude

data class Note(
    val title: String,
    val description: String,
    val priority: Int,
    val tags: MutableMap<String, Boolean>?
) {
    constructor() : this("", "", -1 , null) // public no argument constructor needed

    @Exclude
    var id: String = ""
}