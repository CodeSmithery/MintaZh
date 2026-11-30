package org.example.mintazh.feladat2;
import org.springframework.boot.SpringApplication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class web {
    public static void main(String[] args) {
        SpringApplication.run(web.class, args);
    }

    @GetMapping("/urlap")
    public String urlap() {
        return "urlap";
    }
    @PostMapping("/process")
    public String process(
            @RequestParam String name,
            @RequestParam String height,
            @RequestParam String weight,
            @RequestParam String city,
            @RequestParam String gender,
            @RequestParam(required = false) String[] other,
            @RequestParam String comment,
            Model model
    ) {
        model.addAttribute("name", name);
        model.addAttribute("height", height);
        model.addAttribute("weight", weight);
        model.addAttribute("city", city);
        model.addAttribute("gender", gender);
        model.addAttribute("other", other);
        model.addAttribute("comment", comment);
        return "process";
    }
}
