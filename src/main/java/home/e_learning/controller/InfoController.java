package home.e_learning.controller;

import home.e_learning.util.InfoPageType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/info")
public class InfoController {

    @GetMapping("/{type}")
    public String showInfoPage(@PathVariable String type, Model model) {

        InfoPageType pageType;

        try {
            pageType = InfoPageType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            return "redirect:/";
        }

        model.addAttribute("title", pageType.getTitle());
        model.addAttribute("content", pageType.getContent());

        return "info";
    }
    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}
