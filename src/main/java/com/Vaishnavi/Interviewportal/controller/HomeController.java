
package com.Vaishnavi.Interviewportal.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

import com.Vaishnavi.Interviewportal.entity.User;
import com.Vaishnavi.Interviewportal.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.ui.Model;

// import org.springframework.ui.Model;
@Controller
public class HomeController {

    @Autowired
private UserService userService;
    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login(Model model){
        model.addAttribute ("user",new User());
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@ModelAttribute User user,Model model,HttpSession session) { 

        User dbUser = userService.login(user.getEmail());

        if (dbUser == null){
            // System.out.println("User not found");
            return"login"; // Login Successful
        } 

        // if (dbUser.getPassword().equals(user.getPassword())) {
        //     // save logged-in user in session
        //     session.setAttribute("loggedUser",dbUser);
        //     model.addAttribute("username",dbUser.getName());
        //     return "dashboard";
        // }

        if (dbUser.getPassword().equals(user.getPassword())) {

    // Save logged-in user in session
    session.setAttribute("loggedUser", dbUser);

    // Save username in session
    session.setAttribute("username", dbUser.getName());

    // Send username to dashboard
    model.addAttribute("username", dbUser.getName());

    return "dashboard";
}
        
        return "login";   // Login failed
    
        }

    @GetMapping("/register")
    public String register(Model model){
        model.addAttribute("user",new User());
        return "register";
    }

        @PostMapping("/register")
        public String register(@ModelAttribute User user){
            userService.saveUser(user);
            return "login";
        }


        @GetMapping("/java")
        public String javaQuestions() {
            return "redirect:/learn#java";
        }

        @GetMapping("/springboot")
        public String springBootQuestions() {
             return "redirect:/learn#spring-boot";
        }

        @GetMapping("/sql")
        public String sqlQuestions() {
            return "redirect:/learn#sql";
        }

        @GetMapping("/logout")
        public String logout(HttpSession session) {
            session.invalidate();
            return "redirect:/";
        }

        // @GetMapping("/mocktest")
        // public String mockTest() {
        //     return "mocktest";
        // }

@GetMapping("/profile")
public String profile(Model model,
                      jakarta.servlet.http.HttpSession session) {

    User user = (User) session.getAttribute("loggedUser");

    if (user == null) {
        return "login";
    }

    model.addAttribute("name", user.getName());
    model.addAttribute("email", user.getEmail());

    return "profile";
 }

 @GetMapping("/admin/users")
public String adminUsers(Model model) {

    model.addAttribute("users", userService.getAllUsers());

    return "admin";
}


@GetMapping("/delete/{id}")
public String deleteUser(@PathVariable Long id) {

    userService.deleteUser(id);

    return "redirect:/admin/users";
}

@GetMapping("/edit/{id}")
public String editUser(@PathVariable Long id, Model model) {

    User user = userService.getUserById(id);

    model.addAttribute("user", user);

    return "edit";
}

@PostMapping("/update")
public String updateUser(@ModelAttribute User user) {

    userService.saveUser(user);

    return "redirect:/admin/users";
}

@GetMapping("/dashboard")
public String dashboard(HttpSession session, Model model) {

    User user = (User) session.getAttribute("loggedUser");

    // System.out.println("Logged User = " +user);

    if (user == null) {
        return "redirect:/login";
    }

    model.addAttribute("username", user.getName());

    return "dashboard";
}

@GetMapping("/springboottest")
public String springBootTest() {
    return "redirect:/mock-tests";
}

}
