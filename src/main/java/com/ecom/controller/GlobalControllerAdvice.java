package com.ecom.controller;

import com.ecom.model.UserDtls;
import com.ecom.service.CartService;
import com.ecom.service.CategoryService;
import com.ecom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {
    @Autowired
    private UserService userService;
    @Autowired private CartService cartService;
    @Autowired private CategoryService categoryService;

    @ModelAttribute
    public void addGlobalAttributes(@AuthenticationPrincipal UserDetails currentUser, Model m) {
        if (currentUser != null) {
            // Retrieve User object. Consider caching this in the service layer.
            UserDtls user = userService.getUserByEmail(currentUser.getUsername());
            m.addAttribute("user", user);
            m.addAttribute("countCart", cartService.getCountCart(user.getId()));
        }
        // categories should be cached in categoryService for 2026 performance
        m.addAttribute("categorys", categoryService.getAllActiveCategory());
    }
}
