package com.example.Smart_Contact_Manager.controller;

import com.example.Smart_Contact_Manager.helper.Message;
import com.example.Smart_Contact_Manager.model.Contact;
import com.example.Smart_Contact_Manager.model.User;
import com.example.Smart_Contact_Manager.repo.ContactRepo;
import com.example.Smart_Contact_Manager.repo.UserRepo;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.Optional;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private ContactRepo contactRepo;

    @ModelAttribute
    public void addCommanData(Model model, Principal principal){
        String username = principal.getName();
        User user = userRepo.findByUserName(username);
        model.addAttribute("user", user);
    }

    @RequestMapping("/index")
    public String dashboard(Model model){
        model.addAttribute("title","Add Contact");
        return "normal/user_dashboard";
    }

    @GetMapping("/add-contact")
    public String openAddContactForm(Model model){
        model.addAttribute("title", "Add Contact");
        model.addAttribute("contact", new Contact());
        return "normal/add_contact_form";
    }

    @PostMapping("/process-contact")
    public String processContact(
            @ModelAttribute Contact contact,
            @RequestParam("profileImage") MultipartFile file,
            Principal principal, HttpSession session) {

        try {
            String userName = principal.getName();
            User user = userRepo.findByUserName(userName);

            if (file.isEmpty()) {
                contact.setImage("contact.png");
                System.out.println("File is empty!");
            }
            else {
                contact.setImage(file.getOriginalFilename());
                File saveFile = new ClassPathResource("static/img").getFile();
                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + file.getOriginalFilename());
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            }

            contact.setUser(user);
            user.getContacts().add(contact);
            userRepo.save(user);

            System.out.println("Contact Details: " + contact);
            System.out.println("Contact added to data base");

            session.setAttribute("message", new Message("Successfully Added, Add more !!", "alert-success"));

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            session.setAttribute("message", new Message("Something went wrong!!", "alert-danger"));
        }
        return "normal/add_contact_form";
    }

    @PostMapping("/process-update")
    public String updateHandler(
            @ModelAttribute Contact contact,
            @RequestParam("profileImage") MultipartFile file,
            Principal principal, HttpSession session) {

        try {
            Contact oldContactDetail = contactRepo.findById(contact.getCId()).get();

            if (!file.isEmpty()) {
                // Delete old image if it exists
//                File deleteFile = new ClassPathResource("static/img").getFile();
//                File oldFile = new File(deleteFile, oldContactDetail.getImage());
//                if (oldFile.exists()) {
//                    oldFile.delete();
//                }

                // Save new image
                File saveFile = new ClassPathResource("static/img").getFile();
                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + file.getOriginalFilename());
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

                contact.setImage(file.getOriginalFilename());
            } else {
                contact.setImage(oldContactDetail.getImage());
            }

            String userName = principal.getName();
            User user = userRepo.findByUserName(userName);
            contact.setUser(user);
            contactRepo.save(contact);

            session.setAttribute("message", new Message("Contact updated successfully...", "alert-success"));

        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("message", new Message("Something went wrong while updating contact...", "alert-danger"));
        }

        System.out.println("CONTACT NAME: " + contact.getName());
        System.out.println("CONTACT ID: " + contact.getCId());

        return "redirect:/user/contact/" + contact.getCId();
    }


    @GetMapping("/show-contacts/{page}")
    public String showContacts(@PathVariable("page") Integer page, Model model, Principal principal){
        model.addAttribute("title","Add Contact");
        String username = principal.getName();
        User user = userRepo.findByUserName(username);

        Pageable pageable = PageRequest.of(page,5);
        Page<Contact> contacts = contactRepo.findContactsByUser(user.getId(),pageable);

        model.addAttribute("contacts",contacts);
        model.addAttribute("currentPage",page);
        model.addAttribute("totalPages",contacts.getTotalPages());
        return "normal/show_contacts";
    }

    @GetMapping("/contact/{cId}")
    public String showContactdetail(@PathVariable("cId") Integer cId, Model model, Principal principal){
        String username = principal.getName();
        User user = userRepo.findByUserName(username);

        Optional<Contact> contactOptional = contactRepo.findById(cId);
        Contact contact = contactOptional.get();
        if(user.getId() == contact.getUser().getId()){
            model.addAttribute("contact", contact);
        }
        return "normal/contact_detail";
    }

    @RequestMapping("/delete/{cId}")
    public String deleteContact(@PathVariable("cId") Integer cId, HttpSession session, Principal principal){
        Optional<Contact> contactOptional = contactRepo.findById(cId);
        Contact contact = contactOptional.get();

        String username = principal.getName();
        User user = userRepo.findByUserName(username);
        user.getContacts().remove(contact);
        userRepo.save(user);
        session.setAttribute("message", new Message("content deleted succesfully","alert-success"));
        return "redirect:/user/show-contacts/0";
    }

    @PostMapping("/update-contact/{cid}")
    public String updateForm(@PathVariable("cid") Integer cId, Model model){
        model.addAttribute("title","Update Contact");
        Optional<Contact> contactOptional = contactRepo.findById(cId);
        Contact contact = contactOptional.get();
        model.addAttribute("contact",contact);
        return "normal/update_form";
    }

    @GetMapping("/profile")
    public String profile(Model model){
        model.addAttribute("title","Profile Page");
        return "normal/profile";
    }

    @GetMapping("/settings")
    public String settings(){
        return "normal/settings";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam("oldPassword") String oldpassword,
                                 @RequestParam("newPassword") String newpassword,
                                 Principal principal,
                                 HttpSession session){
        String username = principal.getName();
        User user = userRepo.findByUserName(username);

        if(encoder.matches(oldpassword,user.getPassword())){
            user.setPassword(encoder.encode(newpassword));
            userRepo.save(user);
            session.setAttribute("message",new Message("Password changed successfully...", "alert-success"));
        }
        else {
            session.setAttribute("message", new Message("Please enter correct old Password...", "alert-danger"));
            return "redirect:/user/settings";
        }

        return "redirect:/user/index";
    }
}
