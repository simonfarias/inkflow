package cl.usach.inkflow.presentacion;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ControladorInicio {

    @GetMapping("/login")
    public String ingresar() {
        return "login";
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/trabajos";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado(Model model) {
        model.addAttribute("titulo", "Sin acceso");
        model.addAttribute("mensaje", "Esta pantalla no está disponible para tu rol.");
        return "error";
    }
}
