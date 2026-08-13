package com.peris.prepaco.api;

import com.peris.prepaco.model.Topic;
import com.peris.prepaco.service.TopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/topic")
@RequiredArgsConstructor
public class TopicAPI {
    private final TopicService topicService;

    @GetMapping public List<Topic> findAll() { return topicService.findAll(); }
    @PostMapping public Topic save(@RequestBody Topic topic) { return topicService.save(topic); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { topicService.delete(id); return ResponseEntity.ok().build(); }
}
