package int221.sit.taskboard.services;

import int221.sit.taskboard.entities.itbkk_db.Collaborator;
import int221.sit.taskboard.exceptions.BadRequestException;
import int221.sit.taskboard.repositories.task.CollaboratorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AccessRightService {

    @Autowired
    private CollaboratorRepository collaboratorRepository;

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

    public boolean hasCollaboratorAccess(String userId, String boardId, Collaborator.AccessRight requiredAccess) {
        Collaborator collaborator = collaboratorRepository.findCollaboratorByBoardIdAndUserId(boardId, userId);
        if (collaborator != null) {
            if (requiredAccess == Collaborator.AccessRight.READ) {
                return collaborator.getAccessRight() == Collaborator.AccessRight.READ ||
                        collaborator.getAccessRight() == Collaborator.AccessRight.WRITE; // READ or WRITE
            }
            if (requiredAccess == Collaborator.AccessRight.WRITE) {
                return collaborator.getAccessRight() == Collaborator.AccessRight.WRITE; // Only WRITE
            }
        }
        return false; // No access
    }
}
