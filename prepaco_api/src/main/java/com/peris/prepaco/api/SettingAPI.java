package com.peris.prepaco.api;

import com.peris.prepaco.model.Setting;
import com.peris.prepaco.service.SettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/setting")
@RequiredArgsConstructor
public class SettingAPI {
    private final SettingService settingService;

    @GetMapping public List<Setting> findAll() { return settingService.findAll(); }
    @PostMapping public Setting save(@RequestBody Setting setting) { return settingService.save(setting); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { settingService.delete(id); return ResponseEntity.ok().build(); }
}
