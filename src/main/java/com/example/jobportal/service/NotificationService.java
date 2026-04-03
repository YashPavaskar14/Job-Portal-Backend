package com.example.jobportal.service;

import com.example.jobportal.util.EmailUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final EmailUtil emailUtil;

    public void sendJobAlert(String email, String jobTitle) {
        emailUtil.sendJobAlert(email, jobTitle);
    }
}