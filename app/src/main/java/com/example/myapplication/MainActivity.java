package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.activities.CameraActivity;
import com.example.myapplication.activities.EditorActivity;
import com.example.myapplication.activities.LoginActivity;
import com.example.myapplication.adapters.NotesAdapter;
import com.example.myapplication.database.Note;
import com.example.myapplication.database.NoteDatabase;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvNotes;
    private NotesAdapter adapter;
    private NoteDatabase database;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        rvNotes = findViewById(R.id.rv_notes);
        FloatingActionButton fabAdd = findViewById(R.id.fab_add);
        FloatingActionButton fabScan = findViewById(R.id.fab_scan);
        ImageButton btnLogout = findViewById(R.id.btn_logout);

        rvNotes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotesAdapter();
        rvNotes.setAdapter(adapter);

        database = NoteDatabase.getInstance(this);
        
        database.noteDao().getAllNotes().observe(this, new Observer<List<Note>>() {
            @Override
            public void onChanged(List<Note> notes) {
                adapter.setNotes(notes);
            }
        });

        adapter.setOnNoteClickListener(note -> {
            Intent intent = new Intent(MainActivity.this, EditorActivity.class);
            intent.putExtra("note_id", note.id);
            startActivity(intent);
        });

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EditorActivity.class);
            startActivity(intent);
        });

        fabScan.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CameraActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            
            // Sign out from Google to allow account selection next time
            GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken(getString(R.string.default_web_client_id))
                    .requestEmail()
                    .build();
            GoogleSignIn.getClient(this, gso).signOut().addOnCompleteListener(task -> {
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            });
        });

        // Add Swipe to delete
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                Note note = adapter.getNoteAt(viewHolder.getAdapterPosition());
                showDeleteConfirmation(note);
            }
        }).attachToRecyclerView(rvNotes);
    }

    private void showDeleteConfirmation(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        database.noteDao().delete(note);
                        runOnUiThread(() -> Toast.makeText(MainActivity.this, "Note deleted", Toast.LENGTH_SHORT).show());
                    });
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    adapter.notifyDataSetChanged(); // Restore the item
                })
                .setOnCancelListener(dialog -> adapter.notifyDataSetChanged())
                .show();
    }
}
