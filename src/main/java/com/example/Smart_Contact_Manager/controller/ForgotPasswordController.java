package com.example.Smart_Contact_Manager.controller;

import com.example.Smart_Contact_Manager.model.User;
import com.example.Smart_Contact_Manager.repo.UserRepo;
import com.example.Smart_Contact_Manager.service.EmailService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Random;

@Controller
public class ForgotPasswordController {

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepo repo;

    @Autowired
    BCryptPasswordEncoder bCryptPasswordEncoder;

    Random random = new Random();

    @GetMapping("/forgot")
    public String forgotEmailForm(HttpSession session){
        session.removeAttribute("message");
        return "forgot_email_form";
    }

    @PostMapping("/send-otp")
    public String sendOTP(@RequestParam("email") String email, HttpSession session){
        User user = repo.findByUserName(email);
        if(user == null){
            session.setAttribute("message","There is no user registered with this Email Id");
            return "forgot_email_form";
        }

        int otp = 1000 + random.nextInt(9000);

        String subject="[Rahil-SmartContactManager] Password Reset OTP – Secure Your Account\n";
        String message="We received a request to reset the password for your account.\n\n" +
                "Your One-Time Password (OTP) is: " + otp + "\n\n" +
                "If you did not request this, please ignore this email and don't share it with anyone.";
        String receiver=email;

        boolean flag = emailService.sendEmail(subject, message, receiver);
        if(flag){
            session.setAttribute("myotp",otp);
            session.setAttribute("email",email);
            session.setAttribute("message", "OTP sent to your email!");
            return "verify_otp";
        }
        else{
            session.setAttribute("message","Please Check Your Email Id");
            return "forgot_email_form";
        }
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam("otp") int otp, HttpSession session){
        int myOtp = (Integer) session.getAttribute("myotp");
        String email = (String) session.getAttribute("email");
        if(myOtp == otp){
            User user = repo.findByUserName(email);
            return "password_change_form";
        }
        else{
            session.setAttribute("message", "You Have Entered The Wrong Otp");
            return "verify_otp";
        }
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam("newPassword") String newpassword, HttpSession session){
        String email =(String) session.getAttribute("email");
        User user = repo.findByUserName(email);
        user.setPassword(bCryptPasswordEncoder.encode(newpassword));
        repo.save(user);
        session.removeAttribute("email");
        return "redirect:/signin?change=password changed successfully";
    }

}
