package com.online_question_paper.online_question_paper_download_system.controller;

import java.security.SecureRandom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.online_question_paper.online_question_paper_download_system.entity.Principal;
import com.online_question_paper.online_question_paper_download_system.repository.CollegeRepository;
import com.online_question_paper.online_question_paper_download_system.repository.PrincipalRepository;
import com.online_question_paper.online_question_paper_download_system.service.EmailService;

@Controller
@RequestMapping("/admin/principal")
public class AdminPrincipalController {

    @Autowired
    private PrincipalRepository principalRepo;

    @Autowired
    private CollegeRepository collegeRepo;

    @Autowired
    private EmailService emailService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @GetMapping
    public String page(Model model) {
        reload(model, new Principal());
        return "admin-principal";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Principal principal, Model model) {

        if (principal.getPrincipalCode() == null || principal.getPrincipalCode().trim().isEmpty()) {
            model.addAttribute("error", "Principal Code is required!");
            reload(model, principal);
            return "admin-principal";
        }

        if (principal.getEmail() == null || principal.getEmail().trim().isEmpty()) {
            model.addAttribute("error", "Email is required!");
            reload(model, principal);
            return "admin-principal";
        }

        if (principalRepo.existsById(principal.getPrincipalCode())) {
            model.addAttribute("error", "Principal already exists!");
            reload(model, principal);
            return "admin-principal";
        }

        principal.setPassword(null);
        principal.setStatus("PENDING");
        principalRepo.save(principal);

        return "redirect:/admin/principal";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable String id, Model model) {

        Principal p = principalRepo.findById(id).orElse(null);

        if (p == null) {
            return "redirect:/admin/principal";
        }

        reload(model, p);
        model.addAttribute("editMode", true);
        return "admin-principal";
    }

    @PostMapping("/update")
    public String update(@ModelAttribute Principal principal) {

        Principal old = principalRepo.findById(principal.getPrincipalCode()).orElse(null);

        if (old != null) {
            principal.setPassword(old.getPassword());
        }

        principalRepo.save(principal);
        return "redirect:/admin/principal";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable String id) {
        principalRepo.deleteById(id);
        return "redirect:/admin/principal";
    }

    @GetMapping("/approve/{id}")
    public String approve(@PathVariable String id) {

        Principal p = principalRepo.findById(id).orElse(null);

        if (p != null) {
            String newPassword = null;

            if (p.getPassword() == null) {
                newPassword = generatePassword();
                p.setPassword(encoder.encode(newPassword));
            }

            p.setStatus("APPROVED");
            principalRepo.save(p);

            // Emailed only, never printed or stored as plain text
            if (newPassword != null) {
                emailService.sendPrincipalPassword(p.getEmail(), p.getPrincipalCode(), newPassword);
            }
        }

        return "redirect:/admin/principal";
    }

    private void reload(Model model, Principal principal) {
        model.addAttribute("principals", principalRepo.findAll());
        model.addAttribute("principal", principal);
        model.addAttribute("editMode", false);
        model.addAttribute("colleges", collegeRepo.findAll());
    }

    private String generatePassword() {

        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        SecureRandom r = new SecureRandom();
        StringBuilder pass = new StringBuilder();

        for (int i = 0; i < 10; i++) {
            pass.append(chars.charAt(r.nextInt(chars.length())));
        }

        return pass.toString();
    }
}
