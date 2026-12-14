package com.trieuphu.millionaire_game_backend.service.impl;

import com.trieuphu.millionaire_game_backend.exception.ApiException;
import com.trieuphu.millionaire_game_backend.service.PasswordResetMail;
import jakarta.annotation.PreDestroy;
import java.net.URI;
import java.util.concurrent.RejectedExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class PasswordResetMailImpl implements PasswordResetMail {
    private static final Logger LOG = LoggerFactory.getLogger(PasswordResetMail.class);

    private final JavaMailSender sender;
    private final String from;
    private final URI resetUrl;
    private final ThreadPoolTaskExecutor executor;

    PasswordResetMailImpl(ObjectProvider<JavaMailSender> senders,
                          @Value("${app.auth.password-reset-from}") String from,
                          @Value("${app.auth.password-reset-url}") String resetUrl) {
        this.sender = senders.getIfAvailable();
        this.from = from.strip();
        this.resetUrl = parseResetUrl(resetUrl.strip());

        executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(32);
        executor.setThreadNamePrefix("password-reset-mail-");
        executor.initialize();
    }

    @Override
    public void requireConfigured() {
        if (sender == null || from.isBlank() || resetUrl == null) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Dịch vụ gửi email đặt lại mật khẩu chưa được cấu hình.");
        }
    }

    @Override
    public void sendAfterCommit(String email, String token) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    executor.execute(() -> send(email, token));
                } catch (RejectedExecutionException exception) {
                    LOG.warn("Password reset mail queue is unavailable.");
                }
            }
        });
    }

    private void send(String email, String token) {
        var message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("Đặt lại mật khẩu Ai là triệu phú");
        message.setText("""
                Bạn có thể mở liên kết sau để đặt lại mật khẩu:
                %s?token=%s

                Nếu bạn không yêu cầu đặt lại mật khẩu, hãy bỏ qua email này.
                """.formatted(resetUrl.toASCIIString(), token));

        try {
            sender.send(message);
        } catch (MailException exception) {
            LOG.warn("Password reset email could not be delivered.");
        }
    }

    private static URI parseResetUrl(String configuredUrl) {
        try {
            URI url = URI.create(configuredUrl);
            if (url.getHost() != null && url.getUserInfo() == null
                    && url.getRawQuery() == null && url.getRawFragment() == null
                    && ("https".equalsIgnoreCase(url.getScheme()) || "http".equalsIgnoreCase(url.getScheme()))) {
                return url;
            }
        } catch (IllegalArgumentException exception) {
            return null;
        }
        return null;
    }

    @PreDestroy
    void shutDownExecutor() {
        executor.shutdown();
    }
}
