package com.tabmind.backend.controller;

import com.tabmind.backend.model.Workspace;
import com.tabmind.backend.repository.WorkspaceRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceRepository workspaceRepository;

    @GetMapping
    public List<Workspace> list() {
        return workspaceRepository.findAll();
    }

    @PostMapping
    public Workspace create(@Valid @RequestBody Workspace workspace) {
        workspace.setId(null);
        workspace.setCreatedAt(Instant.now());
        return workspaceRepository.save(workspace);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Workspace> get(@PathVariable String id) {
        return workspaceRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        workspaceRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
