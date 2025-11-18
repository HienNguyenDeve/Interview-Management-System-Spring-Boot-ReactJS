package com.hiennguyen.ims.services.interfaces;

import org.springframework.scheduling.annotation.Async;

import com.hiennguyen.ims.dtos.email.EmailRequestDTO;

public interface IEmailService {
    @Async
    void sendEmailAsync(EmailRequestDTO request);
}
