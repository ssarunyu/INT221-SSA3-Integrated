package int221.sit.taskboard.controller;

import int221.sit.taskboard.DTO.EmailDTO;
import int221.sit.taskboard.exceptions.BadRequestException;
import int221.sit.taskboard.services.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/email")
@CrossOrigin(origins = { "http://localhost:5173", "https://intproj23.sit.kmutt.ac.th" } )
public class EmailController {
    @Autowired
    private EmailService service;

    @PostMapping("")
    public ResponseEntity<String> sendEmail(@RequestBody EmailDTO email) {
        try {
            if(email == null) {
                throw new BadRequestException("Status cannot be null");
            }
            service.sendEmail(email.getTo(), email.getSubject(), email.getBody());
            return ResponseEntity.ok("Email sent successfully!");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to send email: " + e.getMessage());
        }
    }
}
