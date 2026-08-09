package com.tabmind.backend.controller;

import com.tabmind.backend.model.Page;
import com.tabmind.backend.repository.PageRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/pages")
@RequiredArgsConstructor
public class PageController {

    private final PageRepository pageRepository;

    @GetMapping
    public List<Page> list() {
        return pageRepository.findAll();
    }

    @PostMapping
    public Page create(@Valid @RequestBody Page page) {
        page.setId(null);
        page.setCapturedAt(Instant.now());
        return pageRepository.save(page);
    }

    @PostMapping("/bulk")
    public List<Page> createBulk(@RequestBody List<Page> pages) {
        Instant now = Instant.now();
        pages.forEach(p -> {
            p.setId(null);
            p.setCapturedAt(now);
        });
        return pageRepository.saveAll(pages);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Page> get(@PathVariable String id) {
        return pageRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Page> update(@PathVariable String id, @RequestBody Page patch) {
        return pageRepository.findById(id)
                .map(existing -> {
                    if (patch.getNote() != null) existing.setNote(patch.getNote());
                    if (patch.getReadStatus() != null) existing.setReadStatus(patch.getReadStatus());
                    if (patch.getTags() != null) existing.setTags(patch.getTags());
                    if (patch.getSummary() != null) existing.setSummary(patch.getSummary());
                    return ResponseEntity.ok(pageRepository.save(existing));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        pageRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
