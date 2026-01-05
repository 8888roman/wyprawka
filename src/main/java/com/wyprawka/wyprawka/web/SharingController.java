package com.wyprawka.wyprawka.web;

import com.wyprawka.wyprawka.service.PackingListService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class SharingController {

    private final PackingListService packingListService;

    public SharingController(PackingListService packingListService) {
        this.packingListService = packingListService;
    }

    @GetMapping("/share/{token}")
    public String sharedView(@PathVariable String token, Model model) {
        return packingListService.findByShareToken(token)
                .map(dto -> {
                    model.addAttribute("list", dto);
                    return "shared";
                }).orElse("error/404");
    }
}

