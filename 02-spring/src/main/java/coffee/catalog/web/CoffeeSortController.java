package coffee.catalog.web;

import coffee.catalog.model.CoffeeSort;
import coffee.catalog.model.RoastLevel;
import coffee.catalog.model.Roaster;
import coffee.catalog.service.CatalogException;
import coffee.catalog.service.CoffeeSortService;
import coffee.catalog.service.RoasterService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class CoffeeSortController {
    private final CoffeeSortService service;
    private final RoasterService roasterService;

    public CoffeeSortController(CoffeeSortService service, RoasterService roasterService) {
        this.service = service;
        this.roasterService = roasterService;
    }

    @InitBinder("coffeeSort")
    public void bindCoffeeSort(WebDataBinder binder) {
        binder.setAllowedFields("id", "name", "originRegion", "roastLevel", "price", "stock");
        binder.setRequiredFields("stock");
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/coffee-sorts";
    }

    @GetMapping(value = "/coffee-sorts", params = "!action")
    public String list(Model model) {
        model.addAttribute("coffeeSorts", service.findAll());
        return "coffee-sorts";
    }

    @GetMapping(value = "/coffee-sorts", params = "action=add")
    public String add(Model model) {
        model.addAttribute("coffeeSort", new CoffeeSort());
        return form(model, "");
    }

    @GetMapping(value = "/coffee-sorts", params = "action=edit")
    public String edit(@RequestParam("id") Long id, Model model) {
        CoffeeSort coffeeSort = service.find(id);
        if (coffeeSort == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("coffeeSort", coffeeSort);
        return form(model, coffeeSort.getRoaster().getId().toString());
    }

    @PostMapping(value = "/coffee-sorts", params = "action=save")
    public String save(@ModelAttribute("coffeeSort") CoffeeSort coffeeSort, BindingResult binding,
                       @RequestParam(name = "roasterId", defaultValue = "") String roasterId,
                       Model model, HttpServletResponse response) {
        String error;
        if (binding.hasErrors()) {
            error = "Проверьте степень обжарки, цену и остаток.";
        } else {
            try {
                Roaster roaster = new Roaster();
                roaster.setId(Long.valueOf(roasterId));
                coffeeSort.setRoaster(roaster);
                service.save(coffeeSort);
                return "redirect:/coffee-sorts";
            } catch (NumberFormatException e) {
                error = "Выберите обжарщика из списка.";
            } catch (CatalogException e) {
                error = e.getMessage();
            }
        }
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        model.addAttribute("error", error);
        return form(model, roasterId);
    }

    @PostMapping(value = "/coffee-sorts", params = "action=delete")
    public String delete(@RequestParam("id") Long id, Model model, HttpServletResponse response) {
        try {
            service.delete(id);
            return "redirect:/coffee-sorts";
        } catch (CatalogException e) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            model.addAttribute("error", e.getMessage());
            return list(model);
        }
    }

    private String form(Model model, String roasterId) {
        model.addAttribute("roasters", roasterService.findAll());
        model.addAttribute("roastLevels", RoastLevel.values());
        model.addAttribute("selectedRoaster", roasterId);
        return "coffee-sort-form";
    }
}
