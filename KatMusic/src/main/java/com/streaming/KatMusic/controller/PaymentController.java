package com.streaming.KatMusic.controller;

import com.streaming.KatMusic.model.Payment;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.service.PaymentService;
import com.streaming.KatMusic.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;

    @GetMapping("/plans")
    public String showPlans(Principal principal, Model model) {
        User user = userService.getUserByEmail(principal.getName());
        model.addAttribute("user", user);
        return "index_Planes";
    }

    @PostMapping("/upgrade")
    public String upgradePlan(@RequestParam String planType,
            @RequestParam String paymentMethod,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        User user = userService.getUserByEmail(principal.getName());

        Payment payment = new Payment();
        payment.setUser(user);
        payment.setPlanType(planType);
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus("Pending");

        switch (planType) {
            case "Premium":
                payment.setAmount(9.99);
                break;
            case "Familiar":
                payment.setAmount(14.99);
                break;
            default:
                payment.setAmount(0.0);
                break;
        }

        boolean paymentSuccess = paymentService.processPayment(payment);

        if (paymentSuccess) {
            payment.setStatus("Completed");
            paymentService.createPayment(payment);
            userService.updateUserPlan(user.getUser_id(), planType);
            user.setPlan(planType);
            redirectAttributes.addFlashAttribute("success", "¡Plan actualizado exitosamente!");
        } else {
            payment.setStatus("Failed");
            paymentService.createPayment(payment);
            redirectAttributes.addFlashAttribute("error", "Error en el procesamiento del pago. Intente nuevamente.");
        }

        return "redirect:/perfil";
    }

    @GetMapping("/history")
    public String paymentHistory(Principal principal, Model model) {
        User user = userService.getUserByEmail(principal.getName());
        List<Payment> payments = paymentService.getPaymentsByUser(user);
        model.addAttribute("payments", payments);
        model.addAttribute("user", user);
        return "payment_history";
    }
}
