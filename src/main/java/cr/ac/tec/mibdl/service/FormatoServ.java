package cr.ac.tec.mibdl.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import cr.ac.tec.mibdl.data.Formato;
import cr.ac.tec.mibdl.repository.FormatoRepo;

@Service
public class FormatoServ {

    private final FormatoRepo formatoRepository;

    public FormatoServ(FormatoRepo formatoRepository) {
        this.formatoRepository = formatoRepository;
    }

    public List<Formato> getAllFormatos() {
        return formatoRepository.findAll();
    }

    public Optional<Formato> getFormatoById(Integer id) {
        if (id == null || id < 1) {
            return Optional.empty();
        }
        return formatoRepository.findById(id);
    }
}