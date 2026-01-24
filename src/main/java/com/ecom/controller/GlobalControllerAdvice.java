package com.ecom.controller;

import com.ecom.config.CustomUser;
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
    public void addGlobalAttributes(@AuthenticationPrincipal Object currentUser, Model m) {
        if (currentUser != null) {
            UserDtls user = null;
            if (currentUser instanceof CustomUser) {
                user = ((CustomUser) currentUser).getUser();
            } else if (currentUser instanceof UserDetails) {
                // fallback to the username-based lookup
                user = userService.getUserByEmail(((UserDetails) currentUser).getUsername());
            }

            if (user != null) {
                m.addAttribute("user", user);
                m.addAttribute("countCart", cartService.getCountCart(user.getId()));
            }
        }
        m.addAttribute("categorys", categoryService.getAllActiveCategory());
    }
}
