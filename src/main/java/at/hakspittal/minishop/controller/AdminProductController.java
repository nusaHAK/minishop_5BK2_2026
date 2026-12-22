package at.hakspittal.minishop.controller;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import at.hakspittal.minishop.entity.Product;
import at.hakspittal.minishop.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.RequestMapping;


@RequestMapping("/admin/products")
@Controller
// Verwaltet die Produktübersicht sowie das Anlegen, Bearbeiten und Löschen von Produkten.
public class AdminProductController {

    private final ProductService productService;

    AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    // Lädt alle Produkte für die Admin-Übersicht.
    @GetMapping
    public String viewHomePage(Model model) {

        List<Product> listProducts = productService.listAll();
        model.addAttribute("listProductsView", listProducts);

        return "admin/admin_products";  //Seitennamen werden immer als 
                         //String übergeben

    }

    // Erstellt ein leeres Produktobjekt für das Anlegeformular.
    @GetMapping("/new")
    public String showNewProduct(Model model) {

        //Erstellen eines leeren Product-Obj., der anschließend über den View
        //befüllt werden soll. 
        Product product = new Product();
        model.addAttribute("productView", product);

        return "admin/admin_product_form";
    }

    // Prüft Eingaben und speichert ein neues oder bearbeitetes Produkt.
    @PostMapping("/save")
    public String saveProduct(@Valid @ModelAttribute("productView") Product product,
          BindingResult result, Model model) {
       
        if (result.hasErrors()){  //es ist ein Fehler aufgetreten - eine oder mehrere Angaben waren nicht korrekt - das Produkt kann so nicht gespeichert werden
            model.addAttribute("productView", product);  //verwende das Produkt-Objekt nochmal
                                                        //und gib das Objekt mit den bereits richtig ausgefüllten Daten nochmal an den View weiter.
            return "admin/admin_product_form";
        }
        //Speichern des neuen Produkts in der DB
        productService.save(product);
        
        //Nach dem Speichern verlinken auf gewünschte Seite.
        return "redirect:/admin/products";
    }
    
    
    // Lädt ein vorhandenes Produkt in das Bearbeitungsformular.
    @GetMapping("/edit/{id}")
    public String editProductForm(@PathVariable Integer id, Model model) {
        Product product = productService.get(id);
        model.addAttribute("productView", product);

        return "admin/admin_product_form";
    }
    
    // Löscht ein Produkt anhand seiner ID.
    @PostMapping("/delete/{id}")
    public String deleteProductForm(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            productService.delete(id);
        } catch (DataIntegrityViolationException exception) {
            redirect.addFlashAttribute("error", "Das Produkt ist Teil einer Bestellung und kann nicht gelöscht werden.");
        }

        return "redirect:/admin/products";
    }
    
    

}
