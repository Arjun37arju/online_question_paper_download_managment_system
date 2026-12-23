package com.online_question_paper.online_question_paper_download_system.controller;

import com.online_question_paper.online_question_paper_download_system.entity.Principal;
import com.online_question_paper.online_question_paper_download_system.repository.PrincipalRepository;
import com.online_question_paper.online_question_paper_download_system.service.EmailService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;

@Controller
@RequestMapping("/principal")
public class PrincipalAuthController {

    // "pendingPrincipal" = password accepted, OTP not yet verified.
    // "principal" is set only after the OTP is correct.
    private static final String PENDING = "pendingPrincipal";
    private static final int MAX_OTP_ATTEMPTS = 5;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    @Autowired
    private PrincipalRepository principalRepo;

    @Autowired
    private EmailService emailService;

    @GetMapping("/login")
    public String loginPage() {
        return "principal-login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String principalCode,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {

        session.removeAttribute("principal");
        session.removeAttribute(PENDING);

        Principal p = principalRepo.findByPrincipalCode(principalCode);

        if (p == null || p.getPassword() == null
                || !encoder.matches(password, p.getPassword())) {
            model.addAttribute("error", "Invalid Principal Code or password");
            return "principal-login";
        }

        if (!"APPROVED".equals(p.getStatus())) {
            model.addAttribute("error", "Principal not approved yet");
            return "principal-login";
        }

        session.setAttribute(PENDING, p);
        session.setAttribute("otpAttempts", 0);
        sendEmailOtp(p, session);

        return "redirect:/principal/verify-otp";
    }

    @GetMapping("/verify-otp")
    public String verifyOtpPage(HttpSession session, Model model) {

        Principal p = (Principal) session.getAttribute(PENDING);

        if (p == null) {
            return "redirect:/principal/login";
        }

        model.addAttribute("maskedEmail", maskEmail(p.getEmail()));
        return "principal-otp";
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String otp,
                            HttpServletRequest request,
                            HttpSession session,
                            Model model) {

        Principal p = (Principal) session.getAttribute(PENDING);

        if (p == null) {
            return "redirect:/principal/login";
        }

        model.addAttribute("maskedEmail", maskEmail(p.getEmail()));

        String sessionOtp = (String) session.getAttribute("emailOtp");
        Long expiry = (Long) session.getAttribute("emailOtpExpiry");

        if (sessionOtp == null || expiry == null || System.currentTimeMillis() > expiry) {
            session.removeAttribute("emailOtp");
            session.removeAttribute("emailOtpExpiry");
            model.addAttribute("error", "OTP expired. Please login again.");
            return "principal-otp";
        }

        if (!sessionOtp.equals(otp)) {
            int attempts = (Integer) session.getAttribute("otpAttempts") + 1;
            session.setAttribute("otpAttempts", attempts);

            if (attempts >= MAX_OTP_ATTEMPTS) {
                session.invalidate();
                model.addAttribute("error", "Too many wrong OTPs. Please login again.");
                return "principal-login";
            }

            model.addAttribute("error", "Invalid OTP");
            return "principal-otp";
        }

        session.removeAttribute("emailOtp");
        session.removeAttribute("emailOtpExpiry");
        session.removeAttribute("otpAttempts");
        session.removeAttribute(PENDING);
        request.changeSessionId();
        session.setAttribute("principal", p);

        return "redirect:/principal/dashboard";
    }

    @GetMapping("/resend-otp")
    public String resendOtp(HttpSession session, Model model) {

        Principal p = (Principal) session.getAttribute(PENDING);

        if (p == null) {
            return "redirect:/principal/login";
        }

        sendEmailOtp(p, session);

        model.addAttribute("message", "New OTP sent successfully");
        model.addAttribute("maskedEmail", maskEmail(p.getEmail()));
        return "principal-otp";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/principal/login";
    }

    private void sendEmailOtp(Principal p, HttpSession session) {

        String otp = String.valueOf(100000 + random.nextInt(900000));

        session.setAttribute("emailOtp", otp);
        session.setAttribute("emailOtpExpiry", System.currentTimeMillis() + (2 * 60 * 1000));

        emailService.sendOtpEmail(p.getEmail(), otp, p.getPrincipalName());
    }

    private String maskEmail(String email) {

        if (email == null) return "";

        int atIndex = email.indexOf("@");

        if (atIndex <= 2) return email;

        return email.substring(0, 2) + "****" + email.substring(atIndex);
    }
}
