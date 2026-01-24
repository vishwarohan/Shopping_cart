package com.ecom.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.ecom.model.UserDtls;
import com.ecom.repository.UserRepository;
import com.ecom.service.UserService;
import com.ecom.service.impl.UserServiceImpl;
import com.ecom.util.AppConstant;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthFailureHandlerImpl extends SimpleUrlAuthenticationFailureHandler {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserService userService;

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
										AuthenticationException exception) throws IOException, ServletException {

		String email = request.getParameter("username");
		UserDtls userDtls = userRepository.findByEmail(email);
		String errorMessage = "Invalid Email or Password"; // Default message

		if (userDtls != null) {
			if (!userDtls.getIsEnable()) {
				errorMessage = "Your account is inactive";
			} else if (!userDtls.getAccountNonLocked()) {
				if (userService.unlockAccountTimeExpired(userDtls)) {
					errorMessage = "Your account is now unlocked. Please try to login again.";
				} else {
					errorMessage = "Account locked. Please try again after some time.";
				}
			} else {
				// Logic for failed attempts
				if (userDtls.getFailedAttempt() < AppConstant.ATTEMPT_TIME - 1) {
					userService.increaseFailedAttempt(userDtls);
					errorMessage = "Invalid credentials. Attempt " + (userDtls.getFailedAttempt() + 1) + " of 3.";
				} else {
					userService.userAccountLock(userDtls);
					errorMessage = "Your account has been locked due to 3 failed attempts.";
				}
			}
		}

		// Save the specific error message in the session to display on the login page
		request.getSession().setAttribute("errorMsg", errorMessage);

		super.setDefaultFailureUrl("/signin?error");
		super.onAuthenticationFailure(request, response, exception);
	}

}
