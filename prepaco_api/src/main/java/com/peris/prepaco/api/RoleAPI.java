package com.peris.prepaco.api;

import com.peris.prepaco.model.AppRole;
import com.peris.prepaco.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
public class RoleAPI {
    private final RoleService roleService;

    @GetMapping public List<AppRole> findAll() { return roleService.findAll(); }
    @PostMapping public AppRole save(@RequestBody AppRole role) { return roleService.save(role); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { roleService.delete(id); return ResponseEntity.ok().build(); }
}
