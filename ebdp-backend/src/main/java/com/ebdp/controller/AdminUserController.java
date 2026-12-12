package com.ebdp.controller;

import com.ebdp.model.User;
import com.ebdp.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserService users;
    public AdminUserController(UserService users){this.users=users;}

    @GetMapping("/users")
    public List<User> allUsers(){return users.getAllUsers();}

    @PutMapping("/users/{id}/toggle-status")
    public ResponseEntity<?> toggleStatus(@PathVariable Long id){
        try{return ResponseEntity.ok(users.toggleUserEnabled(id));}
        catch(IllegalArgumentException ex){return ResponseEntity.status(404).body(Map.of("success",false,"message",ex.getMessage()));}
        catch(IllegalStateException ex){return ResponseEntity.badRequest().body(Map.of("success",false,"message",ex.getMessage()));}
    }
}
