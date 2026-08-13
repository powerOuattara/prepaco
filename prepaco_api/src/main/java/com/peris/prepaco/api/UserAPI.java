package com.peris.prepaco.api;

import com.peris.prepaco.dao.UserDAO;
import com.peris.prepaco.dto.SearchRequestDTO;
import com.peris.prepaco.model.AppUser;
import com.peris.prepaco.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserAPI {

    private final UserService userService;
    private final UserDAO userDAO;

    @GetMapping("/all")
    public List<AppUser> findAll() {
        return userService.findAll();
    }

    @PostMapping("/role")
    public Page<AppUser> findAll(@RequestBody SearchRequestDTO request) {
        return userService.findAll(request);
    }

    @PostMapping("/add")
    public AppUser add(@RequestBody @Valid AppUser user) {
        return userService.save(user);
    }

    @PostMapping("/update")
    public AppUser update(@RequestBody AppUser user, Authentication authentication) {
        return userService.update(user, authentication.getName());
    }

    @PostMapping("/update-picture")
    public ResponseEntity<Void> updatePicture(@RequestBody String photoBase64, Authentication authentication) throws Exception {
        userService.updatePicture(photoBase64, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@RequestBody AppUser user) {
        userService.resetPassword(user.getPassword(), user.getPhone());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/update-password")
    public ResponseEntity<Void> updatePassword(@RequestBody String password, Authentication authentication) {
        userService.updatePassword(password, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/add-client")
    public ResponseEntity<AppUser> addClient(@RequestBody AppUser user) {
        if (userDAO.existsByPhone(user.getPhone())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.ok(userService.addClient(user));
    }
}
