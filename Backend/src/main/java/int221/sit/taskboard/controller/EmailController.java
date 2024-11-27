package int221.sit.taskboard.controller;

import int221.sit.taskboard.DTO.EmailDTO;
import int221.sit.taskboard.services.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/email")
public class EmailController {
    @Autowired
    private EmailService service;

    @PostMapping("")
    public ResponseEntity<String> sendEmail(@RequestBody EmailDTO email) {
        try {
            service.sendEmail(email.getTo(), email.getSubject(), email.getBody());
            return ResponseEntity.ok("Email sent successfully!");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to send email: " + e.getMessage());
        }
    }
}
