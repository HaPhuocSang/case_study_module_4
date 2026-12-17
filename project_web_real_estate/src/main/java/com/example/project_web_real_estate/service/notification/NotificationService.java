package com.example.project_web_real_estate.service.notification;

import com.example.project_web_real_estate.converter.notification.NotificationToNotificationDtoConverter;
import com.example.project_web_real_estate.dto.NotificationDto;
import com.example.project_web_real_estate.entity.Account;
import com.example.project_web_real_estate.entity.Employee;
import com.example.project_web_real_estate.entity.Notification;
import com.example.project_web_real_estate.entity.NotificationType;
import com.example.project_web_real_estate.repository.IAccountRepository;
import com.example.project_web_real_estate.repository.IEmployeeRepository;
import com.example.project_web_real_estate.repository.INotificationRepository;
import com.example.project_web_real_estate.repository.INotificationTypeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class NotificationService implements INotificationService{
    private final INotificationRepository notificationRepository;
    private final NotificationToNotificationDtoConverter notificationToNotificationDtoConverter;
    private final IAccountRepository accountRepository;
    private final IEmployeeRepository employeeRepository;
    private final INotificationTypeRepository  notificationTypeRepository;

    public NotificationService(INotificationRepository notificationRepository, NotificationToNotificationDtoConverter notificationToNotificationDtoConverter, IAccountRepository accountRepository, IEmployeeRepository employeeRepository, INotificationTypeRepository notificationTypeRepository) {
        this.notificationRepository = notificationRepository;
        this.notificationToNotificationDtoConverter = notificationToNotificationDtoConverter;
        this.accountRepository = accountRepository;
        this.employeeRepository = employeeRepository;
        this.notificationTypeRepository = notificationTypeRepository;
    }

    @Override
    public Page<NotificationDto> findAll(Integer page, Integer size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by("updatedAt").descending());
        return notificationRepository.findAllNotDeleted(pageable).map(notificationToNotificationDtoConverter::convert);
    }

    @Override
    public Page<NotificationDto> findAllNotificationsUntilNow(Integer page, Integer size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by("updatedAt").descending());
        return notificationRepository.findAllPublished(LocalDateTime.now(), pageable).map(notificationToNotificationDtoConverter::convert);
    }

    @Override
    @Transactional
    public void createNotification(NotificationDto notificationDto, String username) {
        if (notificationDto.getId() != null && notificationRepository.existsById(notificationDto.getId())) {
            throw new IllegalArgumentException("Thông báo này đã tồn tại!");
        }
        Employee employee = requireAdminEmployee(username);
        Notification notification = new Notification();
        notification.setTitle(notificationDto.getTitle());
        notification.setContent(notificationDto.getContent());
        notification.setNotificationDate(notificationDto.getNotificationDate());
        notification.setNotificationType(findNotificationType(notificationDto.getNotificationTypeId()));
        notification.setEmployee(employee);
        notification.setIsDeleted(false);
        notificationRepository.save(notification);
    }

    private Employee requireAdminEmployee(String username) {
        Account account = accountRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản này!"));
        if (!Objects.equals(account.getRole().getRoleName(), "ROLE_ADMIN")){
            throw new IllegalArgumentException("Bạn không có quyền thực hiện chức năng này!");
        }
        Employee employee = employeeRepository.findEmployeeNotDeletedByAccountUsername(username);
        if (employee == null) {
            throw new IllegalArgumentException("Không tìm thấy thành viên này!");
        }
        return employee;
    }

    private NotificationType findNotificationType(Long notificationTypeId) {
        return notificationTypeRepository.findById(notificationTypeId).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy loại thông báo này!"));
    }

    @Override
    @Transactional
    public void updateNotification(NotificationDto notificationDto, String username) {
        Notification notification = notificationRepository.findNotDeletedById(notificationDto.getId());
        if (notification == null) {
            throw new IllegalArgumentException("Không tìm thấy thông báo này!");
        }
        Employee employee = requireAdminEmployee(username);
        notification.setTitle(notificationDto.getTitle());
        notification.setContent(notificationDto.getContent());
        notification.setNotificationDate(notificationDto.getNotificationDate());
        notification.setNotificationType(findNotificationType(notificationDto.getNotificationTypeId()));
        notification.setEmployee(employee);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void deleteNotification(Long id, String username) {
        Notification notification = notificationRepository.findNotDeletedById(id);
        if (notification == null) {
            throw new IllegalArgumentException("Không tìm thấy thông báo này!");
        }
        Employee employee = requireAdminEmployee(username);
        notification.setEmployee(employee);
        notification.setIsDeleted(true);
        notificationRepository.save(notification);
    }

    @Override
    public NotificationDto findNotification(Long id) {
        Notification notification = notificationRepository.findNotDeletedById(id);
        if (notification == null) {
            throw new IllegalArgumentException("Không tìm thấy thông báo này!");
        }
        return notificationToNotificationDtoConverter.convert(notification);
    }

    @Override
    public NotificationDto findPublishedNotification(Long id) {
        LocalDateTime localDateTime = LocalDateTime.now();
        Notification notification = notificationRepository.findPublishedById(id, localDateTime);
        if (notification == null) {
            throw new IllegalArgumentException("Không tìm thấy thông báo này!");
        }
        return notificationToNotificationDtoConverter.convert(notification);
    }
}
