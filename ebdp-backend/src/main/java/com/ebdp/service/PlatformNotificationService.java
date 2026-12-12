package com.ebdp.service;

import com.ebdp.dto.PlatformNotificationResponse;
import com.ebdp.model.PlatformNotification;
import com.ebdp.model.User;
import com.ebdp.repository.PlatformNotificationRepository;
import com.ebdp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PlatformNotificationService {
    private final PlatformNotificationRepository notifications;
    private final UserRepository users;
    public PlatformNotificationService(PlatformNotificationRepository notifications,UserRepository users){
        this.notifications=notifications;this.users=users;
    }
    public void notifyUser(Long userId,String title,String message){
        users.findById(userId).ifPresent(user->{
            PlatformNotification n=new PlatformNotification();n.setUser(user);
            n.setTitle(title);n.setMessage(message);notifications.save(n);
        });
    }
    public void notifyVerifiedTechnicians(String title,String message){
        users.findByRoleAndTechnicianVerifiedTrue(com.ebdp.model.Role.TECHNICIAN).stream()
                .filter(User::isEnabled).forEach(u->notifyUser(u.getId(),title,message));
    }
    @Transactional(readOnly=true)
    public List<PlatformNotificationResponse> mine(Long userId){
        return notifications.findByUser_IdOrderByCreatedAtDesc(userId).stream()
                .map(PlatformNotificationResponse::from).toList();
    }
    public PlatformNotificationResponse markRead(Long userId,Long notificationId){
        PlatformNotification n=notifications.findByIdAndUser_Id(notificationId,userId)
                .orElseThrow(()->new IllegalArgumentException("Notification was not found."));
        if(n.getReadAt()==null)n.setReadAt(LocalDateTime.now());
        return PlatformNotificationResponse.from(n);
    }
}