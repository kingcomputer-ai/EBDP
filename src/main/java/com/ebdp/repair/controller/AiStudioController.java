package com.ebdp.repair.controller;

import com.ebdp.repair.security.CustomUserDetails;
import com.ebdp.repair.service.OpenAiImageService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ai-studio")
public class AiStudioController {
    private final OpenAiImageService imageService;

    public AiStudioController(OpenAiImageService imageService) {
        this.imageService = imageService;
    }

    @GetMapping
    public String studio() {
        return "ai/studio";
    }

    @PostMapping("/generate")
    public String generate(@AuthenticationPrincipal CustomUserDetails user,
                           @RequestParam String prompt,
                           RedirectAttributes redirectAttributes) {
        try {
            OpenAiImageService.GeneratedMedia result = imageService.generate(user.getUserId(), prompt);
            redirectAttributes.addFlashAttribute("generatedMediaPath", result.path());
            redirectAttributes.addFlashAttribute("generatedImageId", result.imageId());
            redirectAttributes.addFlashAttribute("successMessage", "Your image has been generated. You can now animate it as a GIF.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/ai-studio";
    }

    @PostMapping("/animate")
    public String animate(@AuthenticationPrincipal CustomUserDetails user,
                          @RequestParam String imageId,
                          RedirectAttributes redirectAttributes) {
        try {
            String imagePath = imageService.getImagePath(user.getUserId(), imageId);
            String gifPath = imageService.animate(user.getUserId(), imageId);
            redirectAttributes.addFlashAttribute("generatedMediaPath", imagePath);
            redirectAttributes.addFlashAttribute("animatedMediaPath", gifPath);
            redirectAttributes.addFlashAttribute("generatedImageId", imageId);
            redirectAttributes.addFlashAttribute("successMessage", "Your image has been converted into an animated GIF.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/ai-studio";
    }
}
