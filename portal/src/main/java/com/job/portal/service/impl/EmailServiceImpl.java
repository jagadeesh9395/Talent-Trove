package com.job.portal.service.impl;

import com.job.portal.dto.JobDto;
import com.job.portal.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.UnsupportedEncodingException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender emailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.email.from}")
    private String fromName;

    // Email subjects
    @Value("${app.email.job-notification-subject:New Job Alert: %s}")
    private String jobNotificationSubject;

    @Value("${app.email.daily-digest-subject:Your Daily Job Digest - %s}")
    private String dailyDigestSubject;

    @Value("${app.email.weekly-digest-subject:Your Weekly Job Digest - %s}")
    private String weeklyDigestSubject;

    @Value("${app.email.verification-subject:Please verify your email}")
    private String verificationSubject;

    @Value("${app.email.subscription-confirmation-subject:Subscription Confirmed}")
    private String subscriptionConfirmationSubject;

    @Value("${app.email.unsubscribe-confirmation-subject:You're unsubscribed}")
    private String unsubscribeConfirmationSubject;

    // Email templates
    private static final String VERIFICATION_EMAIL_TEMPLATE = "email/verification-email";
    private static final String JOB_NOTIFICATION_TEMPLATE = "email/job-notification";
    private static final String DAILY_DIGEST_TEMPLATE = "email/daily-digest";
    private static final String WEEKLY_DIGEST_TEMPLATE = "email/weekly-digest";
    private static final String SUBSCRIPTION_CONFIRMATION_TEMPLATE = "email/subscription-confirmation";
    private static final String UNSUBSCRIBE_CONFIRMATION_TEMPLATE = "email/unsubscribe-confirmation";

    // Formatters
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMMM d, yyyy");
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);

    @Async
    @Override
    public void sendVerificationEmail(String to, String verificationLink) {
        try {
            log.info("Sending verification email to: {}", to);

            String verificationUrl = baseUrl + "/subscriptions/verify?token=" + verificationLink;
            String subject = String.format(verificationSubject, LocalDate.now().format(dateFormatter));

            // Prepare the evaluation context
            Context context = new Context();
            context.setVariable("verificationUrl", verificationUrl);
            context.setVariable("currentDate", LocalDate.now().format(dateFormatter));

            // Process the template
            String emailContent = templateEngine.process(VERIFICATION_EMAIL_TEMPLATE, context);

            // Send the email
            sendEmail(to, subject, emailContent, true);
            log.info("Verification email sent successfully to: {}", to);

        } catch (Exception e) {
            log.error("Failed to send verification email to: {}", to, e);
        }
    }

    @Async
    @Override
    public void sendJobNotificationEmail(String to, String recipientName, String jobTitle, String jobDescription, String jobUrl) {
        try {
            log.info("Sending job notification email to: {} - Job: {}", to, jobTitle);

            String subject = String.format(jobNotificationSubject, jobTitle);
            String jobDetailsUrl = baseUrl + jobUrl;
            String applicationUrl = jobDetailsUrl + "/apply";

            // Prepare the evaluation context
            Context context = new Context();
            context.setVariable("to", to);
            context.setVariable("recipientName", recipientName);
            context.setVariable("jobTitle", jobTitle);
            context.setVariable("jobDescription", jobDescription);
            context.setVariable("jobDetailsUrl", jobDetailsUrl);
            context.setVariable("applicationUrl", applicationUrl);
            context.setVariable("currentDate", LocalDate.now().format(dateFormatter));
            context.setVariable("unsubscribeUrl", baseUrl + "/subscriptions/unsubscribe?email=" + to);
            context.setVariable("baseUrl", baseUrl);
            
            // Set default values for optional fields
            context.setVariable("companyName", "");
            context.setVariable("location", "");
            context.setVariable("jobType", "");

            // Process the template
            String emailContent = templateEngine.process(JOB_NOTIFICATION_TEMPLATE, context);

            // Send the email
            sendEmail(to, subject, emailContent, true);
            log.info("Job notification email sent successfully to: {}", to);

        } catch (Exception e) {
            log.error("Failed to send job notification email to: {}", to, e);
            throw new RuntimeException("Failed to send job notification email", e);
        }
    }

    /**
     * Sends a job notification email with all job details
     * @param to Recipient email
     * @param recipientName Recipient's name
     * @param jobDto Job details
     */
    @Async
    public void sendJobNotificationEmail(String to, String recipientName, JobDto jobDto) {
        if (jobDto == null) {
            log.error("JobDto cannot be null when sending job notification email to: {}", to);
            return;
        }
        
        String jobTitle = jobDto.getTitle();
        String jobDescription = jobDto.getDescription();
        String jobUrl = jobDto.getJobUrl();
        
        try {
            log.info("Sending job notification email to: {} - Job: {}", to, jobTitle);

            String subject = String.format(jobNotificationSubject, jobTitle);
            String jobDetailsUrl = baseUrl + jobUrl;
            String applicationUrl = jobDetailsUrl + "/apply";

            // Prepare the evaluation context
            Context context = new Context();
            context.setVariable("to", to);
            context.setVariable("recipientName", recipientName);
            context.setVariable("jobTitle", jobTitle);
            context.setVariable("jobDescription", jobDescription);
            context.setVariable("jobDetailsUrl", jobDetailsUrl);
            context.setVariable("applicationUrl", applicationUrl);
            context.setVariable("currentDate", LocalDate.now().format(dateFormatter));
            context.setVariable("unsubscribeUrl", baseUrl + "/subscriptions/unsubscribe?email=" + to);
            context.setVariable("baseUrl", baseUrl);
            
            // Set job details
            context.setVariable("companyName", jobDto.getCompanyName());
            context.setVariable("location", jobDto.getLocation());
            context.setVariable("jobType", jobDto.getEmploymentType());
            
            // Format salary if available
            String salaryInfo = "";
            if (jobDto.getSalaryMin() != null || jobDto.getSalaryMax() != null) {
                String currency = jobDto.getSalaryCurrency() != null ? jobDto.getSalaryCurrency() : "";
                if (jobDto.getSalaryMin() != null && jobDto.getSalaryMax() != null) {
                    salaryInfo = String.format("%s%s - %s%s", currency, 
                            currencyFormatter.format(jobDto.getSalaryMin()),
                            currency, 
                            currencyFormatter.format(jobDto.getSalaryMax()));
                } else if (jobDto.getSalaryMin() != null) {
                    salaryInfo = String.format("%s%s (Min)", currency, currencyFormatter.format(jobDto.getSalaryMin()));
                } else if (jobDto.getSalaryMax() != null) {
                    salaryInfo = String.format("Up to %s%s", currency, currencyFormatter.format(jobDto.getSalaryMax()));
                }
            }
            context.setVariable("salaryInfo", salaryInfo);
            
            // Process the template
            String emailContent = templateEngine.process(JOB_NOTIFICATION_TEMPLATE, context);

            // Send the email
            sendEmail(to, subject, emailContent, true);
            log.info("Job notification email sent successfully to: {}", to);

        } catch (Exception e) {
            log.error("Failed to send job notification email to: {}", to, e);
            throw new RuntimeException("Failed to send job notification email", e);
        }
    }
    
    // Keep the old method signature for backward compatibility
    @Async
    public void sendJobNotificationEmail(String to, String recipientName, String jobTitle, String jobUrl) {
        sendJobNotificationEmail(to, recipientName, jobTitle, "", jobUrl);
    }

    @Async
    @Override
    public void sendWeeklyJobDigest(String to, String recipientName, List<JobDto> jobs) {
        if (jobs == null || jobs.isEmpty()) {
            log.info("No jobs to send in weekly digest to: {}", to);
            return;
        }

        try {
            log.info("Sending weekly job digest to: {} with {} jobs", to, jobs.size());

            String subject = String.format(weeklyDigestSubject, LocalDate.now().format(dateFormatter));

            // Prepare the evaluation context
            Context context = new Context();
            context.setVariable("recipientName", recipientName);
            context.setVariable("jobs", jobs);
            context.setVariable("totalJobs", jobs.size());
            context.setVariable("currentDate", LocalDate.now().format(dateFormatter));
            context.setVariable("weekStartDate", LocalDate.now().minusDays(7).format(dateFormatter));
            context.setVariable("weekEndDate", LocalDate.now().format(dateFormatter));
            context.setVariable("formatter", currencyFormatter);

            // Process the template
            String emailContent = templateEngine.process(WEEKLY_DIGEST_TEMPLATE, context);

            // Send the email
            sendEmail(to, subject, emailContent, true);
            log.info("Weekly digest sent successfully to: {} with {} jobs", to, jobs.size());

        } catch (Exception e) {
            log.error("Failed to send weekly digest to: {}", to, e);
            throw new RuntimeException("Failed to send weekly digest", e);
        }
    }

    @Async
    @Override
    public void sendSubscriptionConfirmation(String to, String recipientName) {
        try {
            log.info("Sending subscription confirmation to: {}", to);

            String subject = subscriptionConfirmationSubject;

            // Prepare the evaluation context
            Context context = new Context();
            context.setVariable("recipientName", recipientName);
            context.setVariable("currentDate", LocalDate.now().format(dateFormatter));
            context.setVariable("unsubscribeUrl", baseUrl + "/subscriptions/unsubscribe?email=" + to);

            // Process the template
            String emailContent = templateEngine.process(SUBSCRIPTION_CONFIRMATION_TEMPLATE, context);

            // Send the email
            sendEmail(to, subject, emailContent, true);
            log.info("Subscription confirmation sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send subscription confirmation to: {}", to, e);
            throw new RuntimeException("Failed to send subscription confirmation", e);
        }
    }

    @Async
    @Override
    public void sendDailyJobDigest(String to, String recipientName, List<JobDto> jobs) {
        if (jobs == null || jobs.isEmpty()) {
            log.info("No jobs to send in daily digest to: {}", to);
            return;
        }

        try {
            log.info("Sending daily job digest to: {} with {} jobs", to, jobs.size());

            String subject = String.format(dailyDigestSubject, LocalDate.now().format(dateFormatter));

            // Prepare the evaluation context
            Context context = new Context();
            context.setVariable("recipientName", recipientName);
            context.setVariable("jobs", jobs);
            context.setVariable("totalJobs", jobs.size());
            context.setVariable("currentDate", LocalDate.now().format(dateFormatter));
            context.setVariable("formatter", currencyFormatter);

            // Process the template
            String emailContent = templateEngine.process(DAILY_DIGEST_TEMPLATE, context);

            // Send the email
            sendEmail(to, subject, emailContent, true);
            log.info("Daily digest sent successfully to: {} with {} jobs", to, jobs.size());

        } catch (Exception e) {
            log.error("Failed to send daily digest to: {}", to, e);
            throw new RuntimeException("Failed to send daily digest", e);
        }
    }

    /**
     * Helper method to send emails
     */
    private void sendEmail(String to, String subject, String content, boolean isHtml) throws MessagingException, UnsupportedEncodingException {
        try {
            log.debug("Creating MimeMessage for: {}", to);
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(getInternetAddress(fromEmail, fromName));
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, isHtml);

            log.debug("Sending email to: {} with subject: {}", to, subject);
            emailSender.send(message);
            log.info("Successfully sent email to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to: " + to, e);
            throw e;
        }
    }

    private InternetAddress getInternetAddress(String address, String personal) throws AddressException, UnsupportedEncodingException {
        return new InternetAddress(address, personal);
    }
}


