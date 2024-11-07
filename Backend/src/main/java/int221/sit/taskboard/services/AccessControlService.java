package int221.sit.taskboard.services;

import int221.sit.taskboard.entities.itbkk_db.Boards;
import int221.sit.taskboard.entities.itbkk_db.Collaborator;
import int221.sit.taskboard.exceptions.AccessDeniedException;
import int221.sit.taskboard.exceptions.ItemNotFoundException;
import int221.sit.taskboard.repositories.task.BoardRepository;
import int221.sit.taskboard.repositories.task.CollaboratorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AccessControlService {

    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private CollaboratorRepository collaboratorRepository;

    @Autowired
    private AccessRightService accessRightService;

    public boolean hasAccess(String userId, String boardId, String token, Collaborator.AccessRight requiredAccess) {
        Boards board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ItemNotFoundException("Board not found"));

        boolean isOwner = board.getOwnerId().equals(userId);
        boolean isPrivate = board.getBoardVisibility() == Boards.Visibility.PRIVATE;
        boolean isPublic = board.getBoardVisibility() == Boards.Visibility.PUBLIC;
        boolean hasValidToken = (token != null && !token.isEmpty());

        // ตรวจสอบการเข้าถึงตามสถานะของบอร์ด
        if (isPublic && !hasValidToken) {
            return true; // อนุญาตเข้าถึงบอร์ด public โดยไม่มี token
        }

        if (isPrivate  && !hasValidToken) {
            throw new AccessDeniedException("Access denied: private board requires authentication.");
        }

        if (isOwner || (isPublic && requiredAccess == Collaborator.AccessRight.READ)) {
            return true; // อนุญาตให้เจ้าของหรือบอร์ด public เข้าถึง
        }

        // ตรวจสอบสิทธิ์ของผู้ร่วมงาน
        return accessRightService.hasCollaboratorAccess(userId, boardId, requiredAccess);
    }
}
