package int221.sit.taskboard.controller;

import int221.sit.taskboard.DTO.InvitationResponse;
import int221.sit.taskboard.DTO.boards.BoardDTO;
import int221.sit.taskboard.DTO.collaborators.*;
import int221.sit.taskboard.Jwt.JwtTokenUtil;
import int221.sit.taskboard.entities.itbkk_db.Boards;
import int221.sit.taskboard.entities.itbkk_db.Collaborator;
import int221.sit.taskboard.entities.itbkk_db.UserList;
import int221.sit.taskboard.entities.itbkk_shared.Users;
import int221.sit.taskboard.exceptions.AccessDeniedException;
import int221.sit.taskboard.exceptions.BadRequestException;
import int221.sit.taskboard.exceptions.ConflictException;
import int221.sit.taskboard.exceptions.ItemNotFoundException;
import int221.sit.taskboard.repositories.task.BoardRepository;
import int221.sit.taskboard.repositories.task.CollaboratorRepository;
import int221.sit.taskboard.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/v3/boards")
@CrossOrigin(origins = {"http://localhost:5173", "https://intproj23.sit.kmutt.ac.th"})
public class CollaboratorController {
    @Autowired
    private CollaboratorService collaboratorService;

    @Autowired
    private BoardService boardService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private AccessControlService accessControlService;

    @Autowired
    private AccessRightService accessRightService;

    @Autowired
    private UserService userService;

    @Autowired
    private InvitationService invitationService;
    @GetMapping("/{board_id}/collabs")
    public ResponseEntity<CollaboratorListResponseDTO> getCollaborators(@PathVariable("board_id") String boardId,
                                                                        @RequestHeader(value = "Authorization", required = false) String token) {
        BoardDTO board = boardService.getBoardById(boardId);

        // ตรวจสอบการเข้าถึงผ่าน AccessControlService
        String access_token = (token != null && !token.isEmpty()) ? token.substring(7) : null;
        String userId = (access_token != null) ? jwtTokenUtil.getUserIdFromToken(access_token) : null;

        boolean checkAccess = accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.READ);
        if (!checkAccess) {
            throw new AccessDeniedException("Access denied");
        }

        CollaboratorListResponseDTO response = collaboratorService.getCollaboratorsByBoardId(boardId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{board_id}/collabs/{collab_id}")
    public ResponseEntity<CollaboratorResponseDTO> getCollaboratorById(@PathVariable("board_id") String boardId,
                                                                       @PathVariable("collab_id") String collabId,
                                                                       @RequestHeader(value = "Authorization", required = false) String token) {
        BoardDTO board = boardService.getBoardById(boardId);

        // ตรวจสอบการเข้าถึงผ่าน AccessControlService
        String access_token = (token != null && !token.isEmpty()) ? token.substring(7) : null;
        String userId = (access_token != null) ? jwtTokenUtil.getUserIdFromToken(access_token) : null;

        boolean checkAccess = accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.READ);
        if (!checkAccess) {
            throw new AccessDeniedException("Access denied");
        }

        CollaboratorResponseDTO response = collaboratorService.getCollaboratorByCollabId(boardId, collabId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{board_id}/collabs")
    public ResponseEntity<BoardWithCollaboratorsDTO> addCollaborator(
            @PathVariable(value = "board_id", required = false) String boardId,
            @RequestBody(required = false) AddCollaboratorRequestDTO collaboratorRequest,
            @RequestHeader(value = "Authorization", required = false) String token) {

        String access_token = (token != null && !token.isEmpty()) ? token.substring(7) : null;
        String userId = (access_token != null) ? jwtTokenUtil.getUserIdFromToken(access_token) : null;

        BoardDTO board = boardService.getBoardById(boardId);

        if (!board.getOwner().getUserId().equals(userId)) {
            throw new AccessDeniedException("Only the board owner can add collaborators.");
        }

        String collaboratorEmail = collaboratorRequest.getEmail();
        if (collaboratorEmail == null || collaboratorEmail.isEmpty()) {
            throw new BadRequestException("Email cannot be empty.");
        }

        String accessRight = collaboratorRequest.getAccessRight();
        if (accessRight == null || accessRight.isEmpty()) {
            throw new BadRequestException("Access right cannot be empty.");
        }

        if (board.getOwner().getEmail().equalsIgnoreCase(collaboratorRequest.getEmail())) {
            throw new ConflictException("Owner cannot be added as a collaborator.");
        }

        // ตรวจสอบ accessRight
        Collaborator.AccessRight accessRightEnum = accessRightService.validateAccessRight(collaboratorRequest.getAccessRight());

        // ตรวจสอบการเข้าถึง
        boolean checkAccess = accessControlService.hasAccess(userId, boardId, token, accessRightEnum);
        if (!checkAccess) {
            throw new AccessDeniedException("Access denied");
        }

        CollaboratorResponseDTO collaboratorResponse = collaboratorService.addCollaborator(boardId, collaboratorEmail, accessRight);

        BoardWithCollaboratorsDTO responseDTO = new BoardWithCollaboratorsDTO();
        responseDTO.setBoardId(board.getId());
        responseDTO.setBoardName(board.getBoardName());

        CollaboratorListResponseDTO collaborators = collaboratorService.getCollaboratorsByBoardId(boardId);
        responseDTO.setCollaborators(collaborators.getCollaborators());

        return ResponseEntity.status(201).body(responseDTO);
    }

    @PatchMapping("/{board_id}/collabs/{collab_id}")
    public ResponseEntity<CollaboratorResponseDTO> updateCollaboratorAccess(
            @PathVariable(value = "board_id", required = false) String boardId,
            @PathVariable(value = "collab_id", required = false) String collabId,
            @RequestBody(required = false) PatchCollaboratorDTO patchCollaboratorDTO,
            @RequestHeader(value = "Authorization", required = false) String token) {

        String access_token = (token != null && !token.isEmpty()) ? token.substring(7) : null;
        String userId = (access_token != null) ? jwtTokenUtil.getUserIdFromToken(access_token) : null;
        BoardDTO board = boardService.getBoardById(boardId);

        // ตรวจสอบสิทธิ์ในการแก้ไขสิทธิ์ของผู้ใช้
        if (!accessRightService.canModifyAccessRights(userId, boardId)) {
            throw new AccessDeniedException("Only the board owner can modify collaborator access rights.");
        }

        // ตรวจสอบ accessRight
        Collaborator.AccessRight accessRightEnum = accessRightService.validateAccessRight(patchCollaboratorDTO.getAccessRight());

        patchCollaboratorDTO.setId(collabId);
        patchCollaboratorDTO.setBoardId(boardId);
        Collaborator updatedCollaborator = collaboratorService.updateCollaborator(patchCollaboratorDTO);

        String collaboratorUserId = updatedCollaborator.getUser().getUserListId();

        CollaboratorResponseDTO responseDTO = new CollaboratorResponseDTO(
                collaboratorUserId,
                updatedCollaborator.getUser().getName(),
                updatedCollaborator.getUser().getEmail(),
                updatedCollaborator.getAccessRight(),
                updatedCollaborator.getAddedOn(),
                updatedCollaborator.getStatus()
        );

        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{board_id}/collabs/{collab_id}")
    public ResponseEntity<Object> removeCollaborator(
            @PathVariable(value = "board_id") String boardId,
            @PathVariable(value = "collab_id") String collabId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        // ตรวจสอบว่าบอร์ดมีอยู่หรือไม่
        BoardDTO board = boardService.getBoardById(boardId);
        if (board == null) {
            throw new ItemNotFoundException("Board not found.");
        }

        // ตรวจสอบ token และดึง userId
        String access_token = (token != null && !token.isEmpty()) ? token.substring(7) : null;
        String userId = (access_token != null) ? jwtTokenUtil.getUserIdFromToken(access_token) : null;
        if (userId == null) {
            throw new AccessDeniedException("Authorization token is missing or invalid.");
        }

        if (accessRightService.canModifyAccessRights(userId, boardId)) {
            CollaboratorResponseDTO collaborator = collaboratorService.getCollaboratorByCollabId(boardId, collabId);
            if (collaborator == null) {
                throw new ItemNotFoundException("Collaborator not found.");
            }
            collaboratorService.removeCollaborator(boardId, collabId);
            return ResponseEntity.ok("Collaborator removed.");
        } else if (accessRightService.isCollaborator(userId, boardId)) {
            if (collabId.equals(userId)) {
                collaboratorService.leaveBoard(boardId, userId);
                return ResponseEntity.ok("You have left the board.");
            } else {
                throw new AccessDeniedException("You do not have permission to remove collaborator.");
            }
        } else {
            throw new AccessDeniedException("You do not have permission to remove collaborator.");
        }
    }

    @GetMapping("/{boardId}/collabs/invitations")
    public ResponseEntity<?> getInvitationPage(@PathVariable String boardId, @RequestHeader("Authorization") String token) {
        // ตรวจสอบ token และดึง userId
        String access_token = (token != null && !token.isEmpty()) ? token.substring(7) : null;
        String userId = (access_token != null) ? jwtTokenUtil.getUserIdFromToken(access_token) : null;
        if (userId == null) {
            // ถ้าไม่พบ userId จาก token
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authorization token is missing or invalid.");
        }

        // ค้นหาคำเชิญที่มีสถานะ PENDING สำหรับ userId และ boardId ที่ระบุ
        List<Collaborator> collaborators = collaboratorService.getCollaboratorWithBoardIdAndUserId(boardId, userId);

        if (collaborators.isEmpty()) {
            // ถ้าไม่พบคำเชิญในบอร์ดนี้สำหรับ user
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Sorry, we couldn't find your active invitation to this board.");
        }

        Collaborator collaborator = collaborators.get(0); // เนื่องจากเราใช้การค้นหาหนึ่งคำเชิญ

        // ตรวจสอบสถานะของคำเชิญ
        if (collaborator.getStatus() != Collaborator.Status.PENDING_INVITE) {
            // ถ้าสถานะไม่เป็น PENDING
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("This invitation has already been accepted or declined.");
        }

        // ค้นหาผู้ที่ส่งคำเชิญ (board owner)
        String inviterId = collaborator.getBoard().getOwnerId();
        Optional<Users> inviterOptional = userService.findById(inviterId);

        if (inviterOptional.isEmpty()) {
            // ถ้าหากไม่พบผู้ส่งคำเชิญ
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Inviter not found.");
        }

        Users inviter = inviterOptional.get();
        String inviterName = inviter.getUsername();
        String accessRight = collaborator.getAccessRight().toString(); // สิทธิ์ที่ถูกมอบให้
        String boardName = collaborator.getBoard().getBoardName(); // ชื่อบอร์ด

        // สร้างข้อความเชิญ
        String invitationMessage = inviterName + " has invited you to collaborate with "
                + accessRight + " access right on " + boardName + " board.";

        // ส่งข้อความเชิญพร้อมปุ่ม Accept และ Decline
        return ResponseEntity.ok(new InvitationResponse(invitationMessage));
    }

    @PostMapping("/{boardId}/collabs/invitations/accept")
    public ResponseEntity<?> acceptInvitation(@PathVariable String boardId, @RequestHeader("Authorization") String token) {
        // ตรวจสอบ token และดึง userId
        String access_token = (token != null && !token.isEmpty()) ? token.substring(7) : null;
        String userId = (access_token != null) ? jwtTokenUtil.getUserIdFromToken(access_token) : null;

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authorization token is missing or invalid.");
        }

        // ตอบรับคำเชิญ
        return invitationService.acceptInvitation(boardId, userId);
    }

    @PostMapping("/{boardId}/collabs/invitations/decline")
    public ResponseEntity<?> declineInvitation(@PathVariable String boardId, @RequestHeader("Authorization") String token) {
        // ตรวจสอบ token และดึง userId
        String access_token = (token != null && !token.isEmpty()) ? token.substring(7) : null;
        String userId = (access_token != null) ? jwtTokenUtil.getUserIdFromToken(access_token) : null;

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authorization token is missing or invalid.");
        }

        // ปฏิเสธคำเชิญ
        return invitationService.declineInvitation(boardId, userId);
    }
}