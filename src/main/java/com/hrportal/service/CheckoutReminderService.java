package com.hrportal.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hrportal.repository.AttendanceRepository;

@Service
public class CheckoutReminderService {
    private final AttendanceRepository attendanceRepository;
    private final NotificationService notifications;
    @Value("${app.attendance.checkout-time:17:30}") private String checkoutTime;
    @Value("${app.attendance.checkout-reminder-minutes:15}") private int reminderMinutes;
    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    public CheckoutReminderService(AttendanceRepository attendanceRepository, NotificationService notifications) {
        this.attendanceRepository = attendanceRepository;
        this.notifications = notifications;
    }

    @Scheduled(cron = "0 * * * * *", zone = "Asia/Kolkata")
    @Transactional
    public void remind() {
        LocalTime end = LocalTime.parse(checkoutTime);
        LocalTime now = LocalTime.now(ZONE);
        if (reminderMinutes <= 0 || now.isBefore(end.minusMinutes(reminderMinutes)) || now.isAfter(end)) return;
        for (var record : attendanceRepository.findPendingCheckoutReminders(LocalDate.now(ZONE))) {
            if (!"ACTIVE".equals(record.getEmployee().getStatus())) continue;
            if (attendanceRepository.claimCheckoutReminder(record.getId()) == 1) {
                notifications.createNotification(record.getEmployee().getEmail(), "EMPLOYEE", "Check-out Reminder",
                    "Your scheduled check-out is at " + end + ". Remember to check out in HR Portal when your work is finished.", "ATTENDANCE");
            }
        }
    }
}
