package int221.sit.taskboard.controller;

import int221.sit.taskboard.DTO.boards.BoardDTO;
import int221.sit.taskboard.DTO.statuses.StatusWithTaskCountDTO;
import int221.sit.taskboard.DTO.tasks.TaskAndStatusInt;
import int221.sit.taskboard.DTO.tasks.TaskAndStatusObjShort;
import int221.sit.taskboard.Jwt.JwtTokenUtil;
import int221.sit.taskboard.entities.itbkk_db.Boards;
import int221.sit.taskboard.entities.itbkk_db.Collaborator;
import int221.sit.taskboard.entities.itbkk_db.StatusList;
import int221.sit.taskboard.entities.itbkk_db.TaskList;
import int221.sit.taskboard.exceptions.AccessDeniedException;
import int221.sit.taskboard.exceptions.BadRequestException;
import int221.sit.taskboard.exceptions.ItemNotFoundException;
import int221.sit.taskboard.services.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v3/boards")
@CrossOrigin(origins = {"http://localhost:5173", "http://ip23ssa3.sit.kmutt.ac.th", "https://intproj23.sit.kmutt.ac.th"})
public class StatusControllerV3 {
    @Autowired
    private StatusServiceV3 statusService;

    @Autowired
    private TaskServiceV3 taskService;

    @Autowired
    private BoardService boardService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private AccessRightService accessRightService;

    @Autowired
    private AccessControlService accessControlService;

    //แสดง status ทั้งหมดใน boards
    @GetMapping("/{board_id}/statuses")
    public ResponseEntity<Object> getAllStatuses(@PathVariable("board_id") String boardId,
                                                 @RequestHeader(value = "Authorization", required = false) String token) {
        BoardDTO boardDTO = boardService.getBoardById(boardId);
        if (boardDTO == null) {
            throw new ItemNotFoundException("Board not found !!!");
        }

        Boards.Visibility visibility = Boards.Visibility.valueOf(boardDTO.getVisibility().toUpperCase());
        // ถ้าเป็นบอร์ด public สามารถเข้าถึงได้โดยไม่ต้องใช้ token
        if (visibility == Boards.Visibility.PUBLIC) {
            List<StatusWithTaskCountDTO> statuses = statusService.getAllStatusesByBoardId(boardId);
            return ResponseEntity.ok(statuses);
        }

        // ตรวจสอบสิทธิ์การเข้าถึงบอร์ดโดยใช้ AccessControlService
        String userId = null;
        if (token != null && token.startsWith("Bearer ")) {
            String jwtToken = token.substring(7);
            userId = jwtTokenUtil.getUserIdFromToken(jwtToken);
        }

        // ตรวจสอบการเข้าถึงโดยใช้ AccessControlService
        if (!accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.WRITE)) {
            throw new AccessDeniedException("Access denied! You are not authorized to add status on this board.");
        }

        // ถ้าเป็นเจ้าของหรือบอร์ดเป็น public ให้ดึงข้อมูลสถานะทั้งหมด
        List<StatusWithTaskCountDTO> statuses = statusService.getAllStatusesByBoardId(boardId);
        return ResponseEntity.ok(statuses);
    }

    //ใช้ status name ในการแสดงเฉพาะ status ที่ต้องการ
//    @GetMapping("/{board_id}/statuses/{status_name}")
//    public List<StatusList> getStatusByName(@PathVariable("board_id") String boardId, @PathVariable("status_name") String statusName) {
//        return statusService.getStatusByNameAndBoardId(boardId, statusName);
//    }

    @GetMapping("/{board_id}/statuses/{status_id}")
    public ResponseEntity<Object> getStatusById(@PathVariable("board_id") String boardId,
                                                @PathVariable("status_id") Integer statusId,
                                                @RequestHeader(value = "Authorization", required = false) String token) {
        BoardDTO boardDTO = boardService.getBoardById(boardId);
        Boards.Visibility visibility = Boards.Visibility.valueOf(boardDTO.getVisibility().toUpperCase());

        // ถ้าเป็นบอร์ด public สามารถเข้าถึงได้โดยไม่ต้องใช้ token
        if (visibility == Boards.Visibility.PUBLIC) {
            StatusList statusList = statusService.getStatusByIdAndBoardId(boardId, statusId);
            if (statusList == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Status not found");
            }
            return ResponseEntity.ok(statusList);
        }

        // ตรวจสอบสิทธิ์การเข้าถึงบอร์ดโดยใช้ AccessControlService
        String userId = null;
        if (token != null && token.startsWith("Bearer ")) {
            String jwtToken = token.substring(7);
            userId = jwtTokenUtil.getUserIdFromToken(jwtToken);
        }

        // ตรวจสอบการเข้าถึงของผู้ใช้โดยใช้ AccessControlService และตรวจสอบสิทธิ์ READ
        if (!accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.READ)) {
            throw new AccessDeniedException("Access denied! You do not have permission to view this status.");
        }

        StatusList statusList = statusService.getStatusByIdAndBoardId(boardId, statusId);
        if (statusList == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Status not found");
        }
        return ResponseEntity.ok(statusList);
    }

    @PostMapping("/{board_id}/statuses")
    public ResponseEntity<Object> createNewStatus(@PathVariable("board_id") String boardId,
                                                  @RequestBody(required = false) StatusList newStatus,
                                                  @RequestHeader("Authorization") String token) {
        BoardDTO boardDTO = boardService.getBoardById(boardId);
        String jwtToken = token.substring(7);
        String userId = jwtTokenUtil.getUserIdFromToken(jwtToken);

        // ตรวจสอบการเข้าถึงโดยใช้ AccessControlService
        if (!accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.WRITE)) {
            throw new AccessDeniedException("Access denied! You are not authorized to add status on this board.");
        }

        if (newStatus == null) {
            throw new BadRequestException("Status cannot be null");
        }

        StatusList statusList = statusService.addNewStatus(boardId, newStatus);
        return ResponseEntity.status(HttpStatus.CREATED).body(statusList);
    }

    @PutMapping("/{board_id}/statuses/{status_id}")
    public ResponseEntity<Object> updateStatusById(@PathVariable("board_id") String boardId,
                                                   @PathVariable("status_id") Integer statusId,
                                                   @RequestBody(required = false) StatusList newStatus,
                                                   @RequestHeader("Authorization") String token) {
        BoardDTO boardDTO = boardService.getBoardById(boardId);
        String jwtToken = token.substring(7);
        String userId = jwtTokenUtil.getUserIdFromToken(jwtToken);

        // ใช้ AccessControlService ในการตรวจสอบสิทธิ์การเขียน
        if (!accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.WRITE)) {
            throw new AccessDeniedException("You are not authorized to update this status.");
        }

        // ถ้าเป็น owner และไม่มีข้อมูล status ใน body ให้ return 400 Bad Request
        if (newStatus == null) {
            throw new BadRequestException("Status cannot be null");
        }

        StatusList statusList = statusService.updateStatus(boardId, statusId, newStatus);
        return ResponseEntity.ok(statusList);
    }

    // ลบ status ที่ต้องการออกจาก board Id
    @DeleteMapping("/{board_id}/statuses/{status_id}")
    public ResponseEntity<StatusList> deleteStatusById(@PathVariable("board_id") String boardId,
                                                       @PathVariable("status_id") Integer statusId,
                                                       @RequestHeader("Authorization") String token) {

        // ดึง userId จาก JWT token
        String jwtToken = token.substring(7);
        String userId = jwtTokenUtil.getUserIdFromToken(jwtToken);

        // ตรวจสอบการเข้าถึงสิทธิ์โดยใช้ AccessControlService
        if (!accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.WRITE)) {
            throw new AccessDeniedException("You are not authorized to delete this status.");
        }

        // ดำเนินการลบ status หลังจากผ่านการตรวจสอบสิทธิ์แล้ว
        return statusService.deleteStatus(boardId, statusId);
    }

    @DeleteMapping("/{board_id}/statuses/{status_id}/{status_newId}")
    public ResponseEntity<List<TaskAndStatusObjShort>> deleteStatusByIdAndTransfer(@PathVariable("board_id") String boardId,
                                                                                   @PathVariable("status_id") Integer statusId,
                                                                                   @PathVariable("status_newId") Integer statusNewId,
                                                                                   @RequestHeader("Authorization") String token) {

        // ดึง userId จาก JWT token
        String jwtToken = token.substring(7);
        String userId = jwtTokenUtil.getUserIdFromToken(jwtToken);

        // ตรวจสอบบอร์ดและดึงข้อมูลบอร์ด
        BoardDTO boardDTO = boardService.getBoardById(boardId);

        // ถ้าไม่เจอบอร์ด ให้ส่ง response ว่าไม่พบข้อมูล
        if (boardDTO == null) {
            throw new ItemNotFoundException("Board not found !!!");
        }

        // ตรวจสอบว่า userId ตรงกับเจ้าของบอร์ดหรือไม่
        boolean isOwner = boardDTO.getOwner() != null && boardDTO.getOwner().getUserId().equals(userId);

        if (!isOwner) {
            // ถ้าผู้ใช้ไม่ใช่เจ้าของบอร์ด ขว้างข้อยกเว้น
            throw new AccessDeniedException("You are not authorized to update this task");
        }

        List<TaskAndStatusObjShort> transferTask = taskService.transferTasking(boardId, statusId, statusNewId);
        statusService.deleteStatus(boardId, statusId);
        return ResponseEntity.status(HttpStatus.OK).body(transferTask);
    }
}
