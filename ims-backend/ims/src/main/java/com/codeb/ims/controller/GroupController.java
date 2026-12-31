
package com.codeb.ims.controller;

import com.codeb.ims.entity.Group;
import com.codeb.ims.service.GroupService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups")
@PreAuthorize("hasRole('ADMIN')")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping
    public ResponseEntity<List<Group>> getAllGroups() {
        return ResponseEntity.ok(groupService.getAllGroups());
    }

    @GetMapping("/active")
    public ResponseEntity<List<Group>> getActiveGroups() {
        return ResponseEntity.ok(groupService.getActiveGroups());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Group> getGroupById(@PathVariable Integer id) {
        return ResponseEntity.ok(groupService.getGroupById(id));
    }

    @PostMapping
    public ResponseEntity<?> createGroup(
            @RequestBody Map<String, String> request) {

        try {
            Group group = groupService.createGroup(
                    request.get("groupName")
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(group);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateGroup(
            @PathVariable Integer id,
            @RequestBody Map<String, String> request) {

        try {
            Group group = groupService.updateGroup(
                    id,
                    request.get("groupName")
            );

            return ResponseEntity.ok(group);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deactivateGroup(@PathVariable Integer id) {

        try {
            Group group = groupService.deactivateGroup(id);

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Group deactivated successfully.",
                            "group", group
                    )
            );

        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<?> activateGroup(@PathVariable Integer id) {

        try {
            return ResponseEntity.ok(
                    groupService.activateGroup(id)
            );

        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", ex.getMessage()));
        }
    }
}
