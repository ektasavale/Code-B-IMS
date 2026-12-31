
package com.codeb.ims.controller;

import com.codeb.ims.entity.Chain;
import com.codeb.ims.service.ChainService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chains")
@PreAuthorize("hasRole('ADMIN')")
public class ChainController {

    private final ChainService chainService;

    public ChainController(ChainService chainService) {
        this.chainService = chainService;
    }

    @GetMapping
    public ResponseEntity<?> getAllChains(
            @RequestParam(required = false) Integer groupId
    ) {
        try {
            List<Chain> chains = groupId == null
                    ? chainService.getAllChains()
                    : chainService.getChainsByGroup(groupId);

            return ResponseEntity.ok(chains);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getChainById(@PathVariable Integer id) {

        try {
            return ResponseEntity.ok(chainService.getChainById(id));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createChain(
            @RequestBody Map<String, Object> request
    ) {
        try {
            String companyName =
                    (String) request.get("companyName");

            String gstnNumber =
                    (String) request.get("gstnNumber");

            Integer groupId = getGroupId(request);

            Chain chain = chainService.createChain(
                    companyName,
                    gstnNumber,
                    groupId
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(chain);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));

        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid Chain details."));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateChain(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> request
    ) {
        try {
            String companyName =
                    (String) request.get("companyName");

            String gstnNumber =
                    (String) request.get("gstnNumber");

            Integer groupId = getGroupId(request);

            Chain chain = chainService.updateChain(
                    id,
                    companyName,
                    gstnNumber,
                    groupId
            );

            return ResponseEntity.ok(chain);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));

        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid Chain details."));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deactivateChain(@PathVariable Integer id) {

        try {
            Chain chain = chainService.deactivateChain(id);

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Chain deactivated successfully.",
                            "chain", chain
                    )
            );

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    private Integer getGroupId(Map<String, Object> request) {

        Object value = request.get("groupId");

        if (value == null) {
            throw new IllegalArgumentException(
                    "Please select a Group."
            );
        }

        if (value instanceof Number number) {
            return number.intValue();
        }

        throw new IllegalArgumentException(
                "Invalid Group ID."
        );
    }
}
