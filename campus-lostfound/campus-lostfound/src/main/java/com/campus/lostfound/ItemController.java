package com.campus.lostfound;
import jakarta.validation.Valid;
import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Controller @RequiredArgsConstructor
public class ItemController {
    private final ItemRepository items;
    private final UserRepository users;
    private final FileStorage storage;

    @ModelAttribute void options(Model m) {
        m.addAttribute("categories", List.of("지갑", "전자기기", "의류", "가방", "카드/신분증", "열쇠", "기타"));
        m.addAttribute("colors", List.of("검정", "흰색", "회색", "파랑", "빨강", "갈색", "기타"));
        m.addAttribute("buildings", List.of("중앙도서관", "학생회관", "공학관", "인문관", "체육관", "기숙사", "기타"));
    }

    @GetMapping("/") String home() { return "redirect:/items"; }

    @GetMapping("/items")
    String list(@RequestParam(defaultValue = "") String type,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "") String color,
            @RequestParam(defaultValue = "") String building,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @RequestParam(defaultValue = "") String q, Model m) {
        m.addAttribute("items", items.search(type, category, color, building,
            start != null ? start : LocalDate.of(1900, 1, 1),
            end != null ? end : LocalDate.of(2999, 12, 31), q.trim()));
        return "list";
    }

    @GetMapping("/my") String mine(Principal p, Model m) {
        m.addAttribute("items", items.findByOwnerEmailOrderByCreatedAtDesc(p.getName()));
        m.addAttribute("mine", true);
        return "list";
    }

    @GetMapping("/items/{id}") String detail(@PathVariable Long id, Principal p, Model m) {
        Item item = find(id);
        m.addAttribute("item", item);
        m.addAttribute("isOwner", p != null && item.getOwner().getEmail().equals(p.getName()));
        return "detail";
    }

    @GetMapping("/items/new")
    String newForm(@RequestParam(defaultValue = "LOST") Item.Type type, Model m) {
        ItemForm form = new ItemForm();
        form.setType(type);
        m.addAttribute("form", form);
        return "form";
    }

    @PostMapping("/items/new")
    String create(@Valid @ModelAttribute("form") ItemForm form, BindingResult result,
            @RequestParam MultipartFile image, Principal p) throws IOException {
        Item item = new Item();
        item.setType(form.getType());
        item.setOwner(users.findByEmail(p.getName()).orElseThrow());
        return save(item, form, result, image);
    }

    @GetMapping("/items/{id}/edit") String editForm(@PathVariable Long id, Principal p, Model m) {
        Item i = owned(id, p);
        ItemForm f = new ItemForm();
        org.springframework.beans.BeanUtils.copyProperties(i, f);
        m.addAttribute("form", f);
        m.addAttribute("id", id);
        return "form";
    }

    @PostMapping("/items/{id}/edit")
    String update(@PathVariable Long id, @Valid @ModelAttribute("form") ItemForm form,
            BindingResult result, @RequestParam MultipartFile image, Principal p, Model m) throws IOException {
        m.addAttribute("id", id);
        return save(owned(id, p), form, result, image);
    }

    @PostMapping("/items/{id}/delete") String delete(@PathVariable Long id, Principal p) throws IOException {
        Item item = owned(id, p);
        items.delete(item);
        storage.delete(item.getImageUrl());
        return "redirect:/my";
    }

    private String save(Item item, ItemForm form, BindingResult result, MultipartFile image) throws IOException {
        if (result.hasErrors()) return "form";
        String old = item.getImageUrl();
        if (!image.isEmpty()) {
            try { item.setImageUrl(storage.save(image)); }
            catch (IllegalArgumentException e) {
                result.reject("image", e.getMessage());
                return "form";
            }
        }
        org.springframework.beans.BeanUtils.copyProperties(form, item, "type");
        items.save(item);
        if (!image.isEmpty()) storage.delete(old);
        return "redirect:/items/" + item.getId();
    }

    private Item find(Long id) {
        return items.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Item owned(Long id, Principal p) {
        Item item = find(id);
        if (!item.getOwner().getEmail().equals(p.getName()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return item;
    }
}
