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

        if (isPublic && requiredAccess == Collaborator.AccessRight.READ && !hasValidToken) {
            return true; // อนุญาตเข้าถึงบอร์ด public โดยไม่มี token สำหรับการอ่านเท่านั้น
        }

        if (isPrivate && !hasValidToken) {
            throw new AccessDeniedException("Access denied: private board requires authentication.");
        }

        if (isOwner) {
            return true;
        }

        // ตรวจสอบ Collaborator
        Collaborator collaborator = collaboratorRepository.findCollaboratorByCollabIdAndBoardId(userId, boardId);
        if (collaborator == null) {
            throw new AccessDeniedException("You are not a collaborator for this board.");
        }

        // ตรวจสอบสถานะของ Collaborator
        if (!collaborator.getStatus().equals(Collaborator.Status.ACTIVE)) {
            throw new AccessDeniedException("Your collaboration request is not active. Access denied.");
        }

        // ตรวจสอบสิทธิ์การเข้าถึงของผู้ใช้ที่ไม่ใช่เจ้าของ
        if (requiredAccess == Collaborator.AccessRight.READ) {
            // ตรวจสอบสิทธิ์การอ่านของผู้ใช้
            if (isPublic || accessRightService.hasReadAccess(userId, boardId)) {
                return true;
            }
        } else if (requiredAccess == Collaborator.AccessRight.WRITE) {
            // ตรวจสอบสิทธิ์การเขียนของผู้ใช้
            if (accessRightService.hasWriteAccess(userId, boardId)) {
                return true;
            }
        }

        throw new AccessDeniedException("You do not have permission to access this board.");
    }
}
