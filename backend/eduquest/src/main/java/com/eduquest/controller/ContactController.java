package com.eduquest.controller;

import com.eduquest.dto.DashboardDtos;
import com.eduquest.entity.ContactMessage;
import com.eduquest.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> submit(@Valid @RequestBody DashboardDtos.ContactRequest req) {
        ContactMessage saved = contactService.submitMessage(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", saved.getId(),
                "message", "Thank you for contacting EduQuest! Our team has received your message."
        ));
    }
}
