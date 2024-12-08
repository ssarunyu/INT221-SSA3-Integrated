package int221.sit.taskboard.services;

import int221.sit.taskboard.entities.itbkk_db.Collaborator;
import int221.sit.taskboard.exceptions.ItemNotFoundException;
import int221.sit.taskboard.repositories.task.CollaboratorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class InvitationService {

    @Autowired
    private CollaboratorRepository collaboratorRepository;

    public ResponseEntity<?> acceptInvitation(String boardId, String userId) {
        // ค้นหาคำเชิญที่มีสถานะ PENDING สำหรับผู้ใช้และบอร์ดที่ระบุ
        Collaborator collaborator = collaboratorRepository.findByUserAndBoardAndStatus(userId, boardId);

        if (collaborator == null) {
            throw new ItemNotFoundException("Invitation not found or already responded.");
        }

        // เปลี่ยนสถานะของคำเชิญเป็น ACTIVE
        collaborator.setStatus(Collaborator.Status.ACTIVE);

        // ใช้สิทธิที่เก็บไว้ในการเชิญ
        Collaborator.AccessRight accessRight = collaborator.getAccessRight();
        collaborator.setAccessRight(accessRight);

        collaboratorRepository.save(collaborator);

        // เพิ่มการแจ้งเตือนหรือดำเนินการอื่นๆ ได้ที่นี่
        return ResponseEntity.ok("You have successfully accepted the invitation.");
    }

    // ปฏิเสธคำเชิญ
    public ResponseEntity<?> declineInvitation(String boardId, String userId) {
        // ค้นหาคำเชิญที่มีสถานะ PENDING สำหรับผู้ใช้และบอร์ดที่ระบุ
        Collaborator collaborator = collaboratorRepository.findByUserAndBoardAndStatus(userId, boardId);

        if (collaborator == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invitation not found or already responded.");
        }

        // ลบคำเชิญออกจากรายการ
        collaboratorRepository.delete(collaborator);

        // เพิ่มการแจ้งเตือนหรือดำเนินการอื่นๆ ได้ที่นี่
        return ResponseEntity.ok("You have successfully declined the invitation.");
    }
}

