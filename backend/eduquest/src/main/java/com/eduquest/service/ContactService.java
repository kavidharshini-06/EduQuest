package com.eduquest.service;

import com.eduquest.dto.DashboardDtos;
import com.eduquest.entity.ContactMessage;
import com.eduquest.exception.ResourceNotFoundException;
import com.eduquest.repository.ContactMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContactService {

    private final ContactMessageRepository contactRepository;

    public ContactService(ContactMessageRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    @Transactional
    public ContactMessage submitMessage(DashboardDtos.ContactRequest req) {
        ContactMessage msg = new ContactMessage(
                req.name.trim(),
                req.email.trim().toLowerCase(),
                req.subject.trim(),
                req.message.trim()
        );
        return contactRepository.save(msg);
    }

    public List<DashboardDtos.ContactMessageResponse> getAllMessages() {
        return contactRepository.findAllByOrderByCreatedAtDesc().stream().map(m -> {
            DashboardDtos.ContactMessageResponse r = new DashboardDtos.ContactMessageResponse();
            r.id = m.getId();
            r.name = m.getName();
            r.email = m.getEmail();
            r.subject = m.getSubject();
            r.message = m.getMessage();
            r.status = m.getStatus();
            r.createdAt = m.getCreatedAt();
            return r;
        }).toList();
    }

    @Transactional
    public void updateStatus(Long id, String status) {
        ContactMessage m = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found."));
        m.setStatus(status);
        contactRepository.save(m);
    }
}
