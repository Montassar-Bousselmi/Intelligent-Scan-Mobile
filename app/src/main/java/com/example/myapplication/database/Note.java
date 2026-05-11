package com.example.myapplication.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class Note {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String content;
    public long createdAt;

    public Note(String content, long createdAt) {
        this.content = content;
        this.createdAt = createdAt;
    }
}
