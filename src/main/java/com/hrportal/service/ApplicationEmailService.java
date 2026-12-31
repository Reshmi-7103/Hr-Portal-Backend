package com.hrportal.service;

import com.hrportal.entity.Candidate;
import com.hrportal.entity.Job;
import org.springframework.stereotype.Service;

@Service
public class ApplicationEmailService {

    private final NotificationService notifications;

    public ApplicationEmailService(NotificationService notifications) {
        this.notifications = notifications;
    }

    // Send a detailed candidate email and a short portal notification.
    public void sendApplicationConfirmation(Candidate candidate, Job job) {

        String emailBody =
                "Hello " + candidate.getFullName() + ",\n\n"
                + "Your job application has been submitted successfully!\n\n"
                + "Job Details:\n"
                + "Job Title: " + job.getJobTitle() + "\n"
                + "Department: " + job.getDepartment() + "\n"
                + "Location: " + job.getLocation() + "\n\n"
                + "Your application status is: APPLIED\n\n"
                + "You can log in to HR Portal to track your application status.\n\n"
                + "Thank you for applying!";

        notifications.createNotification(
                candidate.getEmail(), "CANDIDATE",
                "Application Submitted",
                "Your application for " + job.getJobTitle()
                        + " has been received. Track the status in HR Portal.",
                "APPLICATION", "Application Submitted Successfully", emailBody);

        if (job.getHrUser() != null) {
            String hrEmailBody =
                    "Hello HR Team,\n\n"
                    + "A new application has been submitted.\n\n"
                    + "Candidate: " + candidate.getFullName() + "\n"
                    + "Job Title: " + job.getJobTitle() + "\n"
                    + "Department: " + job.getDepartment() + "\n"
                    + "Location: " + job.getLocation() + "\n"
                    + "Application Status: APPLIED\n\n"
                    + "Please log in to HR Portal to review the application.";

            notifications.createNotification(
                    job.getHrUser().getEmail(), "HR",
                    "New Job Application",
                    "A candidate applied for " + job.getJobTitle()
                            + ". Please review in HR Portal.",
                    "APPLICATION", "New Job Application", hrEmailBody);
        }
    }

    // Send a detailed email whenever HR updates application status.
    public void sendApplicationStatusUpdate(
            Candidate candidate, Job job, String newStatus) {

        String emailBody =
                "Hello " + candidate.getFullName() + ",\n\n"
                + "There is an update regarding your job application.\n\n"
                + "Job Title: " + job.getJobTitle() + "\n"
                + "Department: " + job.getDepartment() + "\n"
                + "Current Application Status: " + newStatus + "\n\n"
                + "Please log in to HR Portal to view your application details.";

        notifications.createNotification(
                candidate.getEmail(), "CANDIDATE",
                "Application Status Update",
                "Your application for " + job.getJobTitle()
                        + " is now " + newStatus + ". Log in to view the details.",
                "APPLICATION", "Application Status Update", emailBody);
    }
}



