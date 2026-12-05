package com.example.notes;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class NoteStore {

    public record Note(int id, String text, String createdAt) {}

    private static final ObjectMapper MAPPER =
            new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    private final Path file;

    public NoteStore(Path file) {
        this.file = file;
    }

    public synchronized List<Note> findAll() throws IOException {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        return MAPPER.readValue(file.toFile(), new TypeReference<List<Note>>() {});
    }

    public synchronized void add(String text) throws IOException {
        List<Note> notes = findAll();
        int nextId = notes.stream().mapToInt(Note::id).max().orElse(0) + 1;
        notes.add(new Note(nextId, text, Instant.now().toString()));

        // Write to a temp file first, then swap it in, so a crash never leaves half a file
        Files.createDirectories(file.getParent());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        MAPPER.writeValue(tmp.toFile(), notes);
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING,
                   StandardCopyOption.ATOMIC_MOVE);
    }
}