package int221.sit.taskboard.services;

import int221.sit.taskboard.entities.itbkk_db.Boards;
import int221.sit.taskboard.entities.itbkk_db.Collaborator;
import int221.sit.taskboard.entities.itbkk_db.UserList;
import int221.sit.taskboard.entities.itbkk_shared.Users;
import int221.sit.taskboard.exceptions.BadRequestException;
import int221.sit.taskboard.repositories.task.UserListRepository;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UserService userService;

    @Autowired
    private BoardService boardService;

    @Value("${team.code}")
    private String teamCode;

    @Value("${app.url}")
    private String appUrl;

    @Autowired
    private UserListRepository userListRepository;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // ฟังก์ชันสำหรับส่งอีเมลทั่วไป
    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("itbkk.ssa3@gmail.com");  // ควรตั้งค่าตามที่ใช้ในโปรเจกต์
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        try {
            mailSender.send(message);
        } catch (Exception e) {
            // หากส่งอีเมลไม่ได้ ควรแจ้งเตือนหรือบันทึกข้อผิดพลาด
            System.out.println("Failed to send email to: " + to);
        }
    }

    // ฟังก์ชันสำหรับส่งอีเมลคำเชิญ
    public void sendInvitationEmail(Boards board, String username, String accessRight) {
        String ownerId = board.getOwnerId();
        UserList userList = userListRepository.findByUserId(ownerId);
        Users user = userService.getUserByUsername(username);
        String recipientEmail = user.getEmail();
        String subject = String.format("ITBKK %s has invited you to collaborate with %s access right on %s board",
                board.getBoardName(), accessRight, board.getBoardName());

        String body = String.format("""
            Hi %s,

            You have been invited to collaborate on the board "%s".

            Access Right: %s

            Please click the link below to accept the invitation:
            %s/%s/board/%s/collab/invitations

            Best regards,
            ITBKK SSA3 Team
            """, user.getName(), board.getBoardName(), accessRight,
                appUrl, teamCode, board.getBoardId());

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("itbkk.ssa3@gmail.com");
        message.setTo(recipientEmail);
        message.setReplyTo("noreply@intproj23.sit.kmutt.ac.th");
        message.setSubject(subject);
        message.setText(body);

        try {
            mailSender.send(message);
        } catch (Exception e) {
            // บันทึกข้อผิดพลาดที่เกิดขึ้น
            LoggerFactory.getLogger(EmailService.class).error("Failed to send email", e);
            throw new BadRequestException("Could not send email. Please try again later.");
        }
    }

}
