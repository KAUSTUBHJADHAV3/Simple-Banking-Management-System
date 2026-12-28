package com.example.banking.controller;

import com.example.banking.model.BankAccount;
import com.example.banking.repository.BankTransactionRepository;
import com.example.banking.service.BankingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
public class BankingController {
    private final BankingService service;
    private final BankTransactionRepository transactions;

    public BankingController(BankingService service, BankTransactionRepository transactions) {
        this.service = service; this.transactions = transactions;
    }

    @GetMapping("/")
    public String home(HttpSession session) {
        return session.getAttribute("accountId") == null ? "redirect:/login" : "redirect:/dashboard";
    }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    @PostMapping("/register")
    public String register(@RequestParam String fullName, @RequestParam String email,
            @RequestParam String password, RedirectAttributes redirect) {
        try {
            if (fullName.isBlank() || email.isBlank() || password.length() < 6)
                throw new IllegalArgumentException("Enter all details. Password must have at least 6 characters.");
            service.register(fullName, email.toLowerCase().trim(), password);
            redirect.addFlashAttribute("success", "Account created. Please log in.");
            return "redirect:/login";
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
            HttpSession session, RedirectAttributes redirect) {
        try {
            BankAccount account = service.login(email.toLowerCase().trim(), password);
            session.setAttribute("accountId", account.getId());
            return "redirect:/dashboard";
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Long id = currentId(session);
        if (id == null) return "redirect:/login";
        BankAccount account = service.getAccount(id);
        model.addAttribute("account", account);
        model.addAttribute("balance", service.getBalance(id));
        model.addAttribute("transactions", transactions.findTop20ByAccountIdOrderByCreatedAtDesc(id));
        return "dashboard";
    }

    @PostMapping("/deposit")
    public String deposit(@RequestParam BigDecimal amount, HttpSession session, RedirectAttributes redirect) {
        return perform(session, redirect, () -> service.deposit(requireId(session), amount), "Deposit successful.");
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestParam BigDecimal amount, HttpSession session, RedirectAttributes redirect) {
        return perform(session, redirect, () -> service.withdraw(requireId(session), amount), "Withdrawal successful.");
    }

    @PostMapping("/transfer")
    public String transfer(@RequestParam String receiverAccount, @RequestParam BigDecimal amount,
            HttpSession session, RedirectAttributes redirect) {
        return perform(session, redirect, () -> service.transfer(requireId(session), receiverAccount.trim(), amount),
                "Transfer successful.");
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private String perform(HttpSession session, RedirectAttributes redirect, Runnable action, String message) {
        if (currentId(session) == null) return "redirect:/login";
        try { action.run(); redirect.addFlashAttribute("success", message); }
        catch (Exception ex) { redirect.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/dashboard";
    }

    private Long currentId(HttpSession session) { return (Long) session.getAttribute("accountId"); }
    private Long requireId(HttpSession session) {
        Long id = currentId(session);
        if (id == null) throw new IllegalArgumentException("Please log in again.");
        return id;
    }
}
