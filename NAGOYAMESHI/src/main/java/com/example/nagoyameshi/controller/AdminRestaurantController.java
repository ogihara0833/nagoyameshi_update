package com.example.nagoyameshi.controller;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.nagoyameshi.entity.Restaurant;
import com.example.nagoyameshi.form.RestaurantEditForm;
import com.example.nagoyameshi.form.RestaurantRegisterForm;
import com.example.nagoyameshi.repository.CategoryRepository;
import com.example.nagoyameshi.repository.RestaurantRepository;
import com.example.nagoyameshi.service.RestaurantService;

@Controller
@RequestMapping("/admin/restaurants")
public class AdminRestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private RestaurantRepository restaurantRepository;

    @GetMapping
    public String index(
        @RequestParam(name = "keyword", required = false) String keyword,
        @RequestParam(name = "sortHolidays", required = false, defaultValue = "false") boolean sortHolidays,
        @PageableDefault(size = 10) Pageable pageable,
        Model model
    ) {
        Page<Restaurant> restaurantPage;

        if (keyword == null || keyword.isBlank()) {
            restaurantPage = sortHolidays
                ? restaurantService.findAllSortedByHolidays(pageable)
                : restaurantService.findAll(pageable);
        } else {
            restaurantPage = sortHolidays
                ? restaurantService.searchByNameSortedByHolidays(keyword, pageable)
                : restaurantService.searchByName(keyword, pageable);
        }

        model.addAttribute("restaurantPage", restaurantPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortHolidays", sortHolidays); 
        return "admin/restaurants/index";
    }


    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("restaurantRegisterForm", new RestaurantRegisterForm());
        model.addAttribute("categoryList", categoryRepository.findAll());
        model.addAttribute("daysOfWeek", DayOfWeek.values());
        return "admin/restaurants/register";
    }

    @PostMapping("/register")
    public String registerSubmit(
        @ModelAttribute("restaurantRegisterForm") @Valid RestaurantRegisterForm form,
        BindingResult bindingResult,
        RedirectAttributes redirectAttributes,
        Model model
    ) {
        if (bindingResult.hasErrors()) {
        	model.addAttribute("restaurantRegisterForm", form);
            model.addAttribute("categoryList", categoryRepository.findAll());
            return "admin/restaurants/register";
        }

        try {
            restaurantService.create(form); 
            redirectAttributes.addFlashAttribute("successMessage", "店舗を登録しました！");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "画像の保存に失敗しました。");
        }

        return "redirect:/admin/restaurants";
    }
    
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") Integer id, Model model) { 

        Restaurant restaurant = restaurantRepository.getReferenceById(id);

        RestaurantEditForm form = RestaurantEditForm.builder()
        	    .id(restaurant.getId())
        	    .name(restaurant.getName())
        	    .description(restaurant.getDescription())
        	    .categoryId(restaurant.getCategory().getId())
        	    .lunchStart(restaurant.getLunchStart())
        	    .lunchEnd(restaurant.getLunchEnd())
        	    .dinnerStart(restaurant.getDinnerStart())
        	    .dinnerEnd(restaurant.getDinnerEnd())
        	    .lunchPriceMin(restaurant.getLunchPriceMin())
        	    .lunchPriceMax(restaurant.getLunchPriceMax())
        	    .dinnerPriceMin(restaurant.getDinnerPriceMin())
        	    .dinnerPriceMax(restaurant.getDinnerPriceMax())
        	    .postalCode(restaurant.getPostalCode())
        	    .address(restaurant.getAddress())
        	    .phoneNumber(restaurant.getPhoneNumber())
        	    .imageName(restaurant.getImageName())
        	    .menuImageName(restaurant.getMenuImageName())
        	    .isFeatured(restaurant.getIsFeatured())
        	    .closedDays(new HashSet<>(restaurant.getHolidays()))
        	    .build();

        model.addAttribute("restaurantEditForm", form);
        model.addAttribute("categoryList", categoryRepository.findAll());
        model.addAttribute("daysOfWeek", DayOfWeek.values());
        
        return "admin/restaurants/edit";
    }

    
    @PostMapping("/{id}/update")
    public String update(
        @PathVariable("id") Integer id,
        @ModelAttribute("restaurantEditForm") @Validated RestaurantEditForm form,
        BindingResult bindingResult,
        RedirectAttributes redirectAttributes,
        Model model
    ) {
        Restaurant existing = restaurantService.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("対象店舗が存在しません"));

        if (form.getMainImageFile() == null || form.getMainImageFile().isEmpty()) {
            form.setImageName(existing.getImageName());
        }
        if (form.getMenuImageFile() == null || form.getMenuImageFile().isEmpty()) {
            form.setMenuImageName(existing.getMenuImageName());
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("restaurantEditForm", form);
            model.addAttribute("categoryList", categoryRepository.findAll());
            model.addAttribute("daysOfWeek", DayOfWeek.values()); 
            return "admin/restaurants/edit";
        }
      
        existing.setIsFeatured(Boolean.TRUE.equals(form.getIsFeatured()));
        existing.setHolidays(new ArrayList<>(form.getClosedDays())); 
        
        if (form.getMainImageFile() != null && !form.getMainImageFile().isEmpty()) {
            restaurantService.deleteFileIfExists(existing.getImageName());
        }
        if (form.getMenuImageFile() != null && !form.getMenuImageFile().isEmpty()) {
            restaurantService.deleteFileIfExists(existing.getMenuImageName());
        }
        
        restaurantService.update(form);
        redirectAttributes.addFlashAttribute("successMessage", "店舗情報を更新しました！");
        return "redirect:/admin/restaurants";
    }

    @GetMapping("/features")
    public String showFeaturedRestaurants(Model model) {
        List<Restaurant> featured = restaurantRepository.findByIsFeaturedTrueOrderByCreatedAtDesc();
        model.addAttribute("featuredRestaurants", featured);
        return "admin/restaurants/features";
    }

    @PostMapping("/{id}/feature-toggle")
    public String toggleFeatured(
        @PathVariable("id") Integer id,
        RedirectAttributes redirectAttributes
    ) {
        Restaurant restaurant = restaurantRepository.getReferenceById(id);
        if (restaurant.getIsFeatured()) {
        	restaurant.setIsFeatured(false);
        } else {
        	restaurant.setIsFeatured(true);
        }
        restaurantRepository.save(restaurant);

        redirectAttributes.addFlashAttribute("successMessage", 
        		restaurant.getIsFeatured() ? "店舗を注目に設定しました！" : "店舗の注目を解除しました！");
        
        return "redirect:/admin/restaurants/" + id + "/edit";
    }
    
    @PostMapping("/{id}/delete")
    public String delete(
        @PathVariable("id") Integer id,
        RedirectAttributes redirectAttributes
    ) {
        restaurantService.deleteById(id); 
        redirectAttributes.addFlashAttribute("successMessage", "店舗情報を削除しました！");
        return "redirect:/admin/restaurants";
    }
}
