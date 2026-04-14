package home.e_learning.controller.admin;

import home.e_learning.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    public String users(Model model) {

        model.addAttribute("users",
                adminUserService.getAllUsers());

        return "admin/users";
    }

    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {

        model.addAttribute("user",
                adminUserService.getUser(id));

        model.addAttribute("roles",
                adminUserService.getAllRoles());

        return "admin/user-edit";
    }

    @PostMapping("/updateRoles")
    public String updateRoles(
            @RequestParam Long userId,
            @RequestParam(required = false) List<Long> roleIds
    ) {

        adminUserService.updateUserRoles(userId, roleIds);

        return "redirect:/admin/users";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {

        adminUserService.deleteUser(id);

        return "redirect:/admin/users";
    }
}
