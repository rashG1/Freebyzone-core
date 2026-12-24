package com.freebyzone.core.room;

import com.freebyzone.core.admin.DecisionRequest;
import com.freebyzone.core.common.CurrentUser;
import com.freebyzone.core.common.ListPage;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/rooms")
public class RoomAdminController {

    private final RoomService rooms;

    public RoomAdminController(RoomService rooms) {
        this.rooms = rooms;
    }

    @GetMapping
    ListPage<RoomView> list(@RequestParam(defaultValue = "ACTIVE") RoomStatus status,
                            @RequestParam(defaultValue = "0") int page) {
        return rooms.list(status, page);
    }

    @GetMapping("/waiting")
    ListPage<RoomView> waiting(@RequestParam(defaultValue = "0") int page) {
        return rooms.waiting(page);
    }

    @PostMapping("/{roomId}/decision")
    RoomView decide(@CurrentUser UUID adminId, @PathVariable UUID roomId, @Valid @RequestBody DecisionRequest request) {
        return rooms.decide(adminId, roomId, request);
    }

    @DeleteMapping("/{roomId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@CurrentUser UUID adminId, @PathVariable UUID roomId) {
        rooms.deleteByAdmin(adminId, roomId);
    }
}
