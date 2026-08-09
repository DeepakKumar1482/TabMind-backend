package com.tabmind.backend.controller;

import com.tabmind.backend.model.Page;
import com.tabmind.backend.model.Session;
import com.tabmind.backend.repository.PageRepository;
import com.tabmind.backend.repository.SessionRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionRepository sessionRepository;
    private final PageRepository pageRepository;

    @GetMapping
    public List<Session> list(@RequestParam(required = false) String workspaceId) {
        return workspaceId == null
                ? sessionRepository.findAll()
                : sessionRepository.findByWorkspaceId(workspaceId);
    }

    @PostMapping
    public Session create(@Valid @RequestBody Session session) {
        session.setId(null);
        session.setCreatedAt(Instant.now());
        return sessionRepository.save(session);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Session> get(@PathVariable String id) {
        return sessionRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/pages")
    public List<Page> pages(@PathVariable String id) {
        return pageRepository.findBySessionId(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        pageRepository.deleteAll(pageRepository.findBySessionId(id));
        sessionRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
