
package com.skillwallet.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtp(String email, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom("nivethanivetha25152@gmail.com");
        message.setTo(email);
        message.setSubject("Skill Wallet - Email Verification OTP");

        message.setText(
            "Hello!\n\n" +
            "Welcome to Skill Wallet.\n\n" +
            "Your email verification OTP is: " + otp + "\n\n" +
            "This OTP is valid for 5 minutes.\n\n" +
            "Please do not share this OTP with anyone.\n\n" +
            "Thank you,\nSkill Wallet Team"
        );

        System.out.println("OTP SENDER: " + message.getFrom());
        System.out.println("OTP RECIPIENT: " + message.getTo()[0]);

        mailSender.send(message);
    }
}
