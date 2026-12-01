package org.example.mintazh.feladat2;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class DolgozoController {

    @Autowired
    private DolgozoRepository repo;

    @GetMapping("/")
    public String index(Model model) {

        model.addAttribute("dolgozok", repo.findAll());

        return "index";
    }

    @GetMapping("/uj")
    public String uj(Model model) {

        model.addAttribute("dolgozo", new Dolgozo());

        return "uj";
    }

    @PostMapping("/ment")
    public String ment(@ModelAttribute Dolgozo dolgozo) {

        repo.save(dolgozo);

        return "redirect:/";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id,
                       Model model) {

        model.addAttribute(
                "dolgozo",
                repo.findById(id).orElseThrow()
        );

        return "edit";
    }

    @GetMapping("/torol/{id}")
    public String torol(@PathVariable Integer id) {

        repo.deleteById(id);

        return "redirect:/";
    }
}
