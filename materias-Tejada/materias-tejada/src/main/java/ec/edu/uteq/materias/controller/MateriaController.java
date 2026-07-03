package ec.edu.uteq.materias.controller;

import ec.edu.uteq.materias.exception.CodigoDuplicadoException;
import ec.edu.uteq.materias.model.Materia;
import ec.edu.uteq.materias.service.MateriaService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/materias")
public class MateriaController {

    private final MateriaService materiaService;

    public MateriaController(MateriaService materiaService) {
        this.materiaService = materiaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("materias", materiaService.listarActivas());
        return "materias/lista";
    }


    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("materia", new Materia());
        model.addAttribute("modoEdicion", false);
        return "materias/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("materia") Materia materia,
                        BindingResult resultado,
                        Model model,
                        HttpServletResponse response,
                        RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            model.addAttribute("modoEdicion", false);
            response.setStatus(HttpStatus.UNPROCESSABLE_ENTITY.value());
            return "materias/formulario";
        }
        try {
            materiaService.crear(materia);
        } catch (CodigoDuplicadoException e) {
            resultado.rejectValue("codigo", "duplicado", e.getMessage());
            model.addAttribute("modoEdicion", false);
            response.setStatus(HttpStatus.UNPROCESSABLE_ENTITY.value());
            return "materias/formulario";
        }
        redirect.addFlashAttribute("mensaje", "Materia creada correctamente");
        return "redirect:/materias";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("materia", materiaService.obtenerActiva(id));
        model.addAttribute("modoEdicion", true);
        return "materias/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("materia") Materia materia,
                             BindingResult resultado,
                             Model model,
                             HttpServletResponse response,
                             RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            materia.setId(id);
            model.addAttribute("modoEdicion", true);
            response.setStatus(HttpStatus.UNPROCESSABLE_ENTITY.value());
            return "materias/formulario";
        }
        try {
            materiaService.actualizar(id, materia);
        } catch (CodigoDuplicadoException e) {
            materia.setId(id);
            resultado.rejectValue("codigo", "duplicado", e.getMessage());
            model.addAttribute("modoEdicion", true);
            response.setStatus(HttpStatus.UNPROCESSABLE_ENTITY.value());
            return "materias/formulario";
        }
        redirect.addFlashAttribute("mensaje", "Materia actualizada correctamente");
        return "redirect:/materias";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        materiaService.eliminarLogicamente(id);
        redirect.addFlashAttribute("mensaje", "Materia eliminada (logicamente)");
        return "redirect:/materias";
    }

    @ExceptionHandler(NoSuchElementException.class)
    public String noEncontrada(HttpServletResponse response, RedirectAttributes redirect) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        redirect.addFlashAttribute("mensaje", "La materia solicitada no existe o esta inactiva");
        return "redirect:/materias";
    }
}
