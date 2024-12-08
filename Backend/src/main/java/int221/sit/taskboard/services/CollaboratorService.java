package int221.sit.taskboard.services;

import int221.sit.taskboard.DTO.collaborators.*;
import int221.sit.taskboard.entities.itbkk_db.Boards;
import int221.sit.taskboard.entities.itbkk_db.Collaborator;
import int221.sit.taskboard.entities.itbkk_db.UserList;
import int221.sit.taskboard.exceptions.BadRequestException;
import int221.sit.taskboard.exceptions.ConflictException;
import int221.sit.taskboard.exceptions.ItemNotFoundException;
import int221.sit.taskboard.repositories.auth.UserRepository;
import int221.sit.taskboard.repositories.task.BoardRepository;
import int221.sit.taskboard.repositories.task.CollaboratorRepository;
import int221.sit.taskboard.repositories.task.UserListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CollaboratorService {

    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserListRepository userListRepository;

    @Autowired
    private CollaboratorRepository collaboratorRepository;

    @Autowired
    private JwtUserDetailsService jwtUserDetailsService;

    @Autowired
    private EmailService emailService;

    // ดึงรายชื่อผู้ร่วมงานทั้งหมดในบอร์ด
    public CollaboratorListResponseDTO getCollaboratorsByBoardId(String boardId) {
        Boards board = boardRepository.findByBoardId(boardId);
        List<Collaborator> collaborators = collaboratorRepository.findByBoard(board);

        List<CollaboratorResponseDTO> collaboratorList = collaborators.stream().map(collaborator -> new CollaboratorResponseDTO(collaborator.getUser().getUserListId(), collaborator.getUser().getName(), collaborator.getUser().getEmail(), collaborator.getAccessRight(), collaborator.getAddedOn(), collaborator.getStatus())).collect(Collectors.toList());

        CollaboratorListResponseDTO response = new CollaboratorListResponseDTO();
        response.setCollaborators(collaboratorList);

        return response;
    }

    public Collaborator getCollaboratorAndBoard(String boardId, String userId) {
        // ค้นหาข้อมูล Collaborator ที่ตรงกับ boardId และ userId
        Collaborator collaborator = collaboratorRepository.findCollaboratorByBoardIdAndUserId(boardId, userId);

        // ถ้าไม่พบข้อมูลใดๆ จะโยน exception
        if (collaborator == null) {
            throw new ItemNotFoundException("Collaborator not found for the specified board and user.");
        }

        // คืนค่า Collaborator ที่ค้นพบ
        return collaborator;
    }

    public CollaboratorResponseDTO getCollaboratorByCollabId(String boardId, String collabId) {
        Collaborator collaborator = collaboratorRepository.findCollaboratorByCollabIdAndBoardId(collabId, boardId);
        if (collaborator == null) {
            throw new ItemNotFoundException("Collaborator not found for the specified board.");
        }

        return new CollaboratorResponseDTO(collaborator.getUser().getUserListId(), collaborator.getUser().getName(), collaborator.getUser().getEmail(), collaborator.getAccessRight(), collaborator.getAddedOn(), collaborator.getStatus());
    }

    public CollaboratorResponseDTO addCollaborator(String boardId, String collaboratorEmail, String accessRight) {
        // ตรวจสอบว่าบอร์ดมีอยู่หรือไม่
        Boards board = boardRepository.findById(boardId).orElseThrow(() -> new ItemNotFoundException("Board not found"));

        // ตรวจสอบว่าผู้ใช้ที่ต้องการเพิ่มมีอยู่ในระบบหรือไม่
        UserDetails userDetails = jwtUserDetailsService.loadUserByEmail(collaboratorEmail.trim());
        if (userDetails == null) {
            throw new ItemNotFoundException("The email you entered was not found. Please check and try again.");
        }

        UserList user = userListRepository.findByUsername(userDetails.getUsername());

        if (user == null) {
            throw new ItemNotFoundException("User not found");
        }

        // ตรวจสอบว่าผู้ใช้เป็นผู้ร่วมงานอยู่แล้วหรือไม่
        if (hasCollaborator(boardId, collaboratorEmail)) {
            throw new ConflictException("The user is already the collaborator or pending collaborator of this board");
        }

        // ตรวจสอบว่า accessRight ที่ได้รับเป็นค่าที่ถูกต้องหรือไม่
        Collaborator.AccessRight accessRightEnum;
        try {
            accessRightEnum = Collaborator.AccessRight.valueOf(accessRight.toUpperCase());
        } catch (BadRequestException e) {
            throw new BadRequestException("Invalid access right provided: " + accessRight);
        }

        // สร้างผู้ร่วมงานใหม่
        Collaborator collaborator = new Collaborator();
        collaborator.setBoard(board);
        collaborator.setUser(user);
        collaborator.setAccessRight(accessRightEnum);
        collaborator.setStatus(Collaborator.Status.PENDING_INVITE);
        collaborator.setAddedOn(ZonedDateTime.now());

        // บันทึกผู้ร่วมงานในฐานข้อมูล
        collaboratorRepository.save(collaborator);
        emailService.sendInvitationEmail(board, userDetails.getUsername(), String.valueOf(collaborator.getAccessRight()));

        // สร้างและส่งกลับ DTO สำหรับผู้ร่วมงานที่ถูกเพิ่ม
        return new CollaboratorResponseDTO(user.getUserListId(), user.getName(), user.getEmail(), collaborator.getAccessRight(), collaborator.getAddedOn(), collaborator.getStatus());
    }

    public Collaborator updateStatus(String collabId, Collaborator.Status status) {
        Collaborator collaborator = collaboratorRepository.findById(collabId).orElseThrow(() -> new RuntimeException("Collaborator not found"));

        collaborator.setStatus(status);
        return collaboratorRepository.save(collaborator);
    }

    public boolean hasCollaborator(String boardId, String collaboratorEmail) {
        Collaborator collaborator = collaboratorRepository.findByBoardIdAndUserEmail(boardId, collaboratorEmail);
        return collaborator != null;
    }

    public Collaborator findCollaboratorByUserIdAndBoardId(String userId, String boardId) {
        // ค้นหา collaborator ที่ตรงกับ userId และ boardId
        return collaboratorRepository.findByBoard_BoardId(boardId).stream().filter(collab -> collab.getUser().getUserListId().equals(userId)).findFirst().orElse(null); // คืนค่า null ถ้าไม่พบ
    }

    public Collaborator updateCollaborator(PatchCollaboratorDTO patchCollaboratorDTO) {
        Collaborator collaborator = collaboratorRepository.findCollaboratorByCollabIdAndBoardId(patchCollaboratorDTO.getId(), patchCollaboratorDTO.getBoardId());
        if (collaborator == null) {
            throw new ItemNotFoundException("Collaborator not found for the specified board.");
        }

        collaborator.setAccessRight(Collaborator.AccessRight.valueOf(patchCollaboratorDTO.getAccessRight().toUpperCase()));
        return collaboratorRepository.save(collaborator);
    }

    public void removeCollaborator(String boardId, String collabId) {
        Collaborator collaborator = collaboratorRepository.findCollaboratorByCollabIdAndBoardId(collabId, boardId);
        if (collaborator == null) {
            throw new ItemNotFoundException("Collaborator not found !");
        }

        collaboratorRepository.delete(collaborator);
    }

    public void leaveBoard(String boardId, String userId) {
        Collaborator collaborator = collaboratorRepository.findCollaboratorByCollabIdAndBoardId(userId, boardId);
        if (collaborator != null) {
            collaboratorRepository.delete(collaborator);
            return;
        }

        throw new ItemNotFoundException("Collaborator not found !!");
    }

    public List<Collaborator> getCollaboratorWithBoardIdAndUserId(String boardId, String userId) {
        List<Collaborator> collaborators = collaboratorRepository.findPendingCollaboratorsByUserIdAndBoardId(userId, boardId);
        if (collaborators == null || collaborators.isEmpty()) {
            throw new ItemNotFoundException("No active invitation found for this board.");
        }
        return collaborators;
    }
}

