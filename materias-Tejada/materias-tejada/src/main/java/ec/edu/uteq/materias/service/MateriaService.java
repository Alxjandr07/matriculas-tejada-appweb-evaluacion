package ec.edu.uteq.materias.service;

import ec.edu.uteq.materias.exception.CodigoDuplicadoException;
import ec.edu.uteq.materias.model.Materia;
import ec.edu.uteq.materias.repository.MateriaRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MateriaService {

    private final MateriaRepository materiaRepository;

    public MateriaService(MateriaRepository materiaRepository) {
        this.materiaRepository = materiaRepository;
    }

    @Transactional(readOnly = true)
    public List<Materia> listarActivas() {
        return materiaRepository.findByActivaTrueOrderByCodigoAsc();
    }

    @Transactional(readOnly = true)
    public Materia obtenerActiva(Long id) {
        return materiaRepository.findById(id)
                .filter(Materia::getActiva)
                .orElseThrow(() -> new NoSuchElementException("Materia no encontrada: " + id));
    }

    @Transactional
    public Materia crear(Materia materia) {
        if (materiaRepository.existsByCodigo(materia.getCodigo())) {
            throw new CodigoDuplicadoException(materia.getCodigo());
        }
        materia.setId(null);
        materia.setActiva(Boolean.TRUE);
        return materiaRepository.save(materia);
    }

    @Transactional
    public Materia actualizar(Long id, Materia datos) {
        Materia existente = obtenerActiva(id);
        if (materiaRepository.existsByCodigoAndIdNot(datos.getCodigo(), id)) {
            throw new CodigoDuplicadoException(datos.getCodigo());
        }
        existente.setCodigo(datos.getCodigo());
        existente.setNombre(datos.getNombre());
        existente.setCreditos(datos.getCreditos());
        existente.setSemestre(datos.getSemestre());
        return materiaRepository.save(existente);
    }

    @Transactional
    public void eliminarLogicamente(Long id) {
        Materia materia = obtenerActiva(id);
        materia.setActiva(Boolean.FALSE);
        materiaRepository.save(materia);
    }
}
