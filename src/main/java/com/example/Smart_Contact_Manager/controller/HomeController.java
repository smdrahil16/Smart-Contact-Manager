package com.example.Smart_Contact_Manager.controller;

import com.example.Smart_Contact_Manager.model.User;
import com.example.Smart_Contact_Manager.repo.UserRepo;
import com.example.Smart_Contact_Manager.service.EmailService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Random;
import com.example.Smart_Contact_Manager.helper.Message;

@Controller
public class HomeController {

    @Autowired
    private EmailService emailService;

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Autowired
    private UserRepo repo;

    @GetMapping("/home")
    public String home(Model m){
        m.addAttribute("title","Smart Way to Manage Your Network");
        return "home";
    }

    @GetMapping("/about")
    public String about(Model m){
        m.addAttribute("title","Smart Way to Manage Your Network");
        return "about";
    }

    @GetMapping("/signup")
    public String signup(Model m){
        m.addAttribute("title","Register Page");
        m.addAttribute("user",new User());
        return "signup";
    }

    @PostMapping("/send-signup-otp")
    public String sendSignupOtp(@ModelAttribute("user") User user,
                                HttpSession session,
                                Model model) {
        // generate OTP
        Random random = new Random();
        int otp = random.nextInt(999999);

        String subject="[Rahil-SmartContactManager] OTP for Registration – Secure Your Account";
        String message="We received a request to register your account in our website.\n"
                + "To proceed, please use the One-Time Password (OTP) given below:\n\n"
                + otp + "\n\n"
                + "If you did not initiate this request, please ignore this email and don't share it with anyone.";

        String receiver=user.getEmail();

        boolean sent = emailService.sendEmail(subject, message, receiver);

        if (!sent) {
            session.setAttribute("message", new Message("Failed to send OTP. Try again.", "alert-danger"));
            return "signup"; // back to signup page
        }

        // store otp and user details temporarily in session
        session.setAttribute("signupOtp", otp);
        session.setAttribute("tempUser", user);

        return "verify_signup_otp"; // go to OTP page
    }

    @PostMapping("/verify-signup-otp")
    public String verifySignupOtp(@RequestParam("otp") int enteredOtp,
                                  HttpSession session,
                                  Model model) {

        Integer otp = (Integer) session.getAttribute("signupOtp");
        User tempUser = (User) session.getAttribute("tempUser");

        if (otp == null || tempUser == null) {
            session.setAttribute("message", new Message("Session expired, please register again.", "alert-danger"));
            return "signup";
        }

        if (otp.equals(enteredOtp)) {
            // OTP matched → save user
            tempUser.setRole("USER");
            tempUser.setEnabled(true);
            tempUser.setImageUrl("default.png");
            tempUser.setPassword(encoder.encode(tempUser.getPassword()));

            repo.save(tempUser);

            // cleanup session
            session.removeAttribute("signupOtp");
            session.removeAttribute("tempUser");

            session.setAttribute("message", new Message("Successfully Registered !!", "alert-success"));
            return "redirect:/signin"; // redirect to login page
        } else {
            session.setAttribute("message", new Message("Invalid OTP, please try again.", "alert-danger"));
            return "verify_signup_otp";
        }
    }

    @GetMapping("/signin")
    public String signin(Model m){
        m.addAttribute("title","Signin Page");
        return "signin";
    }


}
