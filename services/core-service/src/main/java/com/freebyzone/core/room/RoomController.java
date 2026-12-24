package com.freebyzone.core.room;

import com.freebyzone.core.common.CurrentUser;
import com.freebyzone.core.common.ListPage;
import com.freebyzone.core.image.ImageCleaner;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService rooms;
    private final ImageCleaner cleaner;

    public RoomController(RoomService rooms, ImageCleaner cleaner) {
        this.rooms = rooms;
        this.cleaner = cleaner;
    }

    @GetMapping
    ListPage<RoomCard> open(@RequestParam(defaultValue = "0") int page) {
        return rooms.open(page);
    }

    @GetMapping("/{link}")
    RoomPage show(@PathVariable String link) {
        return rooms.show(link);
    }

    @GetMapping("/mine")
    List<RoomView> mine(@CurrentUser UUID userId) {
        return rooms.mine(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RoomView request(@CurrentUser UUID userId, @Valid @RequestBody RoomRequest request) {
        return rooms.request(userId, request);
    }

    @PutMapping("/{roomId}")
    RoomView change(@CurrentUser UUID userId, @PathVariable UUID roomId, @Valid @RequestBody RoomDetails details) {
        return rooms.change(userId, roomId, details);
    }

    @PostMapping("/{roomId}/plan")
    RoomView askForPlan(@CurrentUser UUID userId, @PathVariable UUID roomId, @Valid @RequestBody PlanRequest request) {
        return rooms.askForPlan(userId, roomId, request.plan());
    }

    @DeleteMapping("/{roomId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@CurrentUser UUID userId, @PathVariable UUID roomId) {
        rooms.delete(userId, roomId);
    }

    @PostMapping(path = "/{roomId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    RoomView addImage(@CurrentUser UUID userId, @PathVariable UUID roomId, @RequestParam MultipartFile file) {
        rooms.checkOwner(userId, roomId);
        return rooms.addImage(userId, roomId, cleaner.clean(file));
    }

    @PutMapping("/{roomId}/banner")
    RoomView useBanner(@CurrentUser UUID userId, @PathVariable UUID roomId, @Valid @RequestBody BannerRequest request) {
        return rooms.useBanner(userId, roomId, request.imageId());
    }

    @DeleteMapping("/{roomId}/images/{imageId}")
    RoomView deleteImage(@CurrentUser UUID userId, @PathVariable UUID roomId, @PathVariable UUID imageId) {
        return rooms.deleteImage(userId, roomId, imageId);
    }
}
