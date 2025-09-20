package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.classes.Note
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore


class MainActivity : AppCompatActivity() {
    private lateinit var editTextTags: EditText
    private lateinit var enterPriority: EditText
    private lateinit var editTextTitle: EditText
    private lateinit var editTextDescription: EditText
    private lateinit var saveButton: Button
    private lateinit var loadButton: Button
    private lateinit var showText: TextView

    private val db = FirebaseFirestore.getInstance()
    private val notebookRef: CollectionReference = db.collection("notes")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        editTextTitle = findViewById(R.id.title_input)
        editTextDescription = findViewById(R.id.description_input)
        saveButton = findViewById(R.id.add_button)
        loadButton = findViewById(R.id.load)
        showText = findViewById(R.id.show_text)
        enterPriority = findViewById(R.id.enter_id)
        editTextTags = findViewById(R.id.edit_text_tags)

        saveButton.setOnClickListener {
            addNote()
        }
        loadButton.setOnClickListener {
            loadNotes()
        }
        updateArray()
    }

    override fun onStart() {
        super.onStart()
    }


    private fun addNote() {
        val title = editTextTitle.text.toString().trim()
        val description = editTextDescription.text.toString().trim()
        val priority = enterPriority.text.toString().toIntOrNull() ?: 0   // ✅ safe parse
        val tagsArray = editTextTags.text.toString().trim().split(",")
        val tags = mutableMapOf<String, Boolean>()
        for (tag in tagsArray) {
            tags[tag.trim()] = true
        }
        val note = Note(title, description, priority, tags)
        notebookRef.document("I44mppAuWYLzX2vb40mM").collection("subNote").add(note)
            .addOnSuccessListener {
                Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error saving note", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadNotes() {
        notebookRef.document("I44mppAuWYLzX2vb40mM").collection("subNote")
            .get()
            .addOnSuccessListener {
                var data = ""
                for (documentSnapshot in it) {
                    val note = documentSnapshot.toObject(Note::class.java)
                    note.id = documentSnapshot.id
                    data += "ID: ${note.id}\n"
                    for (tag in note.tags?.keys!!) {
                        data += "\n- $tag"
                    }
                    data += "\n\n"

                }
                showText.text = data
            }.addOnFailureListener {

                Toast.makeText(this@MainActivity, "Error loading notes", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateArray() {
        notebookRef.document("74EUHNeGx1s4pz9HPhPl")
            .update("tags", FieldValue.arrayUnion("new"))
    }


}
