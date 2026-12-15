package customDesign.E_commerce.controller;

import customDesign.E_commerce.dto.*;
import customDesign.E_commerce.entity.*;
import customDesign.E_commerce.repository.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.*;
import java.time.*;
import java.util.*;

@RestController
public class NotificationsController {
    private final NotificationItemRepository notifications;

    public NotificationsController(NotificationItemRepository notifications) {
        this.notifications = notifications;
    }

    @PutMapping("/api/v1/notifications/preferences")
    public ApiResponse<Map<String,Object>> notificationPreferences(@RequestBody Map<String,Object> body) {
        return new ApiResponse<>(true, body);
    }

    @GetMapping("/api/v1/notifications")
    public PagedApiResponse<Map<String,Object>> notifications(Authentication auth,@RequestParam(defaultValue="false") boolean unreadOnly,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
        Page<NotificationItem> result=unreadOnly?notifications.findByRecipientEmailAndReadFlagFalse(auth.getName(),PageRequest.of(page,size)):notifications.findByRecipientEmail(auth.getName(),PageRequest.of(page,size));
        List<Map<String,Object>>data=result.getContent().stream().map(n->{Map<String,Object>m=new LinkedHashMap<>();m.put("id",n.getId());m.put("type",n.getType());m.put("title",n.getTitle());m.put("read",n.isRead());m.put("createdAt",n.getCreatedAt());return m;}).toList();
        return new PagedApiResponse<>(true,data,new PageInfo(result.getNumber(),result.getSize(),result.getTotalElements(),result.getTotalPages()));
    }

    @PutMapping("/api/v1/notifications/{id}/read")
    public ResponseEntity<Void> readNotification(@PathVariable Long id,Authentication auth){
        NotificationItem n=notifications.findById(id).filter(x->auth.getName().equalsIgnoreCase(x.getRecipientEmail())).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Notification not found"));n.setRead(true);notifications.save(n);return ResponseEntity.noContent().build();
    }

    @PutMapping("/api/v1/notifications/read-all")
    public ResponseEntity<Void> readAll(Authentication auth){notifications.findAll().stream().filter(n->auth.getName().equalsIgnoreCase(n.getRecipientEmail())).forEach(n->{n.setRead(true);notifications.save(n);});return ResponseEntity.noContent().build();}
}
