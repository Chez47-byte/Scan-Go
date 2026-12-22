package com.retail.utils;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailUtil {
  private final JavaMailSender mailSender;

  public EmailUtil(JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  public void sendOtpEmail(String toEmail, String otp) {
    SimpleMailMessage message = new SimpleMailMessage();
    message.setTo(toEmail);
    message.setSubject("Your OTP for Retail App");
    message.setText("Your OTP is: " + otp + ". Valid for 10 minutes.");
    mailSender.send(message);
  }
}
