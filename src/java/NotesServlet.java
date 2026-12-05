package com.example.notes;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Path;

@WebServlet("/notes")
public class NotesServlet extends HttpServlet {

    private NoteStore store;

    @Override
    public void init() throws ServletException {
        String path = System.getenv("NOTES_FILE");
        if (path == null || path.isBlank()) {
            throw new ServletException("NOTES_FILE is not set - check ~/tomcat11/bin/setenv.sh");
        }
        store = new NoteStore(Path.of(path));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("notes", store.findAll().reversed());   // newest first
        req.getRequestDispatcher("/WEB-INF/views/notes.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String text = req.getParameter("text");
        if (text != null && !text.isBlank() && text.length() <= 200) {
            store.add(text.strip());
        }
        resp.sendRedirect(req.getContextPath() + "/notes");
    }
}