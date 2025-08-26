package com.example.receipts

import android.content.ContentUris
import android.content.ContentValues
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {
    companion object {
        private const val FILE_NAME = "receipt_data.txt"
        private const val INITIAL_TEXT = "Enter Amount"
    }
    private lateinit var display: TextView  // Reference to the TextView at the top
    private lateinit var dropDownList: Spinner
    private var currentInput = ""  // To hold the current input

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get reference to the TextView (display)
        display = findViewById(R.id.display)
        dropDownList = findViewById(R.id.spinner)

        val items = listOf("Albertsons","Asian Market","Costco","Food City","Fry's","Safeway","Walmart")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dropDownList.adapter = adapter
    }

    public fun onButtonClick(view: View) {
        // Handle button click logic here
        val button = view as Button
        val text = button.text.toString()
        val currentDisplay = display.text.toString()

        // For example, append the button text to the display
        if (INITIAL_TEXT == currentDisplay) {
            display.text = ""  // Clear the display
        }

        if (text == "Del") {
            // Handle deletion of last character
            if (currentDisplay.isNotEmpty()) {
                display.text = currentDisplay.dropLast(1)
            }
        } else {
            display.append(text)
        }
    }

    public fun saveButtonClick(view: View) {
        val amount = display.text.toString()
        val store = dropDownList.selectedItem.toString()
        val currentDate = getCurrentDate()
        val text = "$currentDate,$store,$amount"

        saveFileToDownloads(text)
        clearDisplay()
    }

    // Clear the display and reset the input
    private fun clearDisplay() {
        currentInput = ""
        display.text = INITIAL_TEXT
    }

    private fun getCurrentDate(): String {
        val formatter = java.text.SimpleDateFormat("MM/dd/yyyy", java.util.Locale.getDefault())
        val date = java.util.Date()
        return formatter.format(date)
    }

    private fun saveFileToDownloads(content: String) {
        val resolver = applicationContext.contentResolver
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

        // Step 1: Try to find the existing file
        val projection = arrayOf(MediaStore.Downloads._ID, MediaStore.Downloads.DISPLAY_NAME)
        val selection = "${MediaStore.Downloads.DISPLAY_NAME} = ?"
        val selectionArgs = arrayOf(FILE_NAME)

        val cursor = resolver.query(collection, projection, selection, selectionArgs, null)

        val fileUri: Uri? = if (cursor != null && cursor.moveToFirst()) {
            // File exists — get its Uri
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID))
            ContentUris.withAppendedId(collection, id)
        } else {
            // File does not exist — create a new one
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, FILE_NAME)
                put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            resolver.insert(collection, contentValues)
        }

        cursor?.close()

        fileUri?.let { uri ->
            // Step 2: Open stream in append mode
            resolver.openFileDescriptor(uri, "wa")?.use { pfd ->
                FileOutputStream(pfd.fileDescriptor).use { outputStream ->
                    outputStream.write((content + "\n").toByteArray())
                }
            }

            val values = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }
            resolver.update(uri, values, null, null)

            Toast.makeText(this, "Saved: $content", Toast.LENGTH_SHORT).show()
        } ?: run {
            Toast.makeText(this, "Failed to save or access file.", Toast.LENGTH_SHORT).show()
        }
    }
}