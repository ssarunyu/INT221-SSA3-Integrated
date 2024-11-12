package int221.sit.taskboard.services;

import int221.sit.taskboard.entities.itbkk_db.Collaborator;
import int221.sit.taskboard.entities.itbkk_db.SharedBoard;
import int221.sit.taskboard.exceptions.AccessDeniedException;
import int221.sit.taskboard.exceptions.BadRequestException;
import int221.sit.taskboard.repositories.task.BoardRepository;
import int221.sit.taskboard.repositories.task.CollaboratorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AccessRightService {

    @Autowired
    private CollaboratorRepository collaboratorRepository;

    @Autowired
    private BoardRepository boardRepository;

    public boolean hasReadAccess(String userId, String boardId) {
        // ผู้ใช้สามารถเข้าถึงได้หากเป็นเจ้าของบอร์ดหรือมีสิทธิ์ READ ขึ้นไป
        if (isBoardOwner(userId, boardId)) {
            return true;
        }
        Collaborator collaborator = collaboratorRepository.findCollaboratorByBoardIdAndUserId(boardId, userId);
        return collaborator != null &&
                (collaborator.getAccessRight() == Collaborator.AccessRight.READ ||
                        collaborator.getAccessRight() == Collaborator.AccessRight.WRITE);
    }

    public boolean hasWriteAccess(String userId, String boardId) {
        // ผู้ใช้สามารถทำ CRUD ได้หากเป็นเจ้าของบอร์ดหรือมีสิทธิ์ WRITE
        if (isBoardOwner(userId, boardId)) {
            return true;
        }
        Collaborator collaborator = collaboratorRepository.findCollaboratorByBoardIdAndUserId(boardId, userId);
        return collaborator != null && collaborator.getAccessRight() == Collaborator.AccessRight.WRITE;
    }

    public boolean canModifyAccessRights(String userId, String boardId) {
        // เฉพาะเจ้าของบอร์ดเท่านั้นที่สามารถแก้ไขสิทธิ์ของผู้ใช้คนอื่นได้
        return isBoardOwner(userId, boardId);
    }

    private boolean isBoardOwner(String userId, String boardId) {
        SharedBoard sharedBoard = boardRepository.findSharedBoardByBoardId(boardId);
        return sharedBoard != null && sharedBoard.getOwner() != null && sharedBoard.getOwner().getUserListId().equals(userId);
    }

    public boolean isCollaborator(String userId, String boardId) {
        Collaborator collaborator = collaboratorRepository.findCollaboratorByCollabIdAndBoardId(userId, boardId);
        return collaborator != null;
    }

    public Collaborator.AccessRight validateAccessRight(String accessRight) {
        if (accessRight == null || accessRight.isEmpty()) {
            throw new BadRequestException("Access right cannot be empty.");
        }

        try {
            return Collaborator.AccessRight.valueOf(accessRight.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid access right. Allowed values are READ or WRITE.");
        }
    }
}
