package com.example.myapplication.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.database.Note;
import com.example.myapplication.database.NoteDatabase;

import java.util.concurrent.Executors;

public class EditorActivity extends AppCompatActivity {

    private EditText etContent;
    private NoteDatabase database;
    private int noteId = -1;
    private Note currentNote;
    private ImageButton btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        etContent = findViewById(R.id.et_content);
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnDelete = findViewById(R.id.btn_delete);
        android.widget.Button btnSave = findViewById(R.id.btn_save);

        database = NoteDatabase.getInstance(this);

        noteId = getIntent().getIntExtra("note_id", -1);
        if (noteId != -1) {
            loadNote();
            btnDelete.setVisibility(View.VISIBLE);
        }

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            saveNote();
        });

        btnDelete.setOnClickListener(v -> {
            showDeleteConfirmation();
        });
    }

    private void loadNote() {
        Executors.newSingleThreadExecutor().execute(() -> {
            currentNote = database.noteDao().getNoteById(noteId);
            if (currentNote != null) {
                runOnUiThread(() -> etContent.setText(currentNote.content));
            }
        });
    }

    private void saveNote() {
        String content = etContent.getText().toString().trim();
        if (content.isEmpty()) {
            Toast.makeText(this, "Note is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            if (currentNote == null) {
                Note newNote = new Note(content, System.currentTimeMillis());
                database.noteDao().insert(newNote);
            } else {
                currentNote.content = content;
                database.noteDao().update(currentNote);
            }
            runOnUiThread(() -> {
                Toast.makeText(EditorActivity.this, "Saved", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Delete", (dialog, which) -> deleteNote())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteNote() {
        if (currentNote != null) {
            Executors.newSingleThreadExecutor().execute(() -> {
                database.noteDao().delete(currentNote);
                runOnUiThread(() -> {
                    Toast.makeText(EditorActivity.this, "Note deleted", Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        }
    }
}
