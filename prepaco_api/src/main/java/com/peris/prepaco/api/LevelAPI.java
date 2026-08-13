package com.peris.prepaco.api;

import com.peris.prepaco.model.Level;
import com.peris.prepaco.service.LevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/level")
@RequiredArgsConstructor
public class LevelAPI {
    private final LevelService levelService;

    @GetMapping public List<Level> findAll() { return levelService.findAll(); }
    @PostMapping public Level save(@RequestBody Level level) { return levelService.save(level); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { levelService.delete(id); return ResponseEntity.ok().build(); }
}
