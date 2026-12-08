package br.ufba.matc76.chamado.controller;

import br.ufba.matc76.chamado.model.Chamado;
import br.ufba.matc76.chamado.model.ChamadoCreate;
import br.ufba.matc76.chamado.model.ChamadoResumo;
import br.ufba.matc76.chamado.model.ChamadoResponse;
import br.ufba.matc76.chamado.model.Prioridade;
import br.ufba.matc76.chamado.model.Status;
import br.ufba.matc76.chamado.repository.ChamadoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoRepository repository;

    public ChamadoController(ChamadoRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChamadoResponse cadastrar(@RequestBody ChamadoCreate body) {
        Chamado chamado = new Chamado(
            body.titulo(),
            body.solicitante(),
            body.setor(),
            body.prioridade(),
            body.status() != null ? body.status() : Status.ABERTO
        );

        return ChamadoResponse.from(repository.save(chamado));
    }

    @GetMapping("/{id}")
    public ChamadoResponse buscar(@PathVariable int id) {
        return repository.findById(id)
            .map(ChamadoResponse::from)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping
    public List<ChamadoResponse> listar() {
        return repository.findAllByOrderByIdAsc().stream()
            .map(ChamadoResponse::from)
            .toList();
    }

    @GetMapping("/setor")
    public List<ChamadoResponse> filtrarPorSetor(@RequestParam String nome) {
        return repository.findBySetorIgnoreCaseOrderByIdAsc(nome).stream()
            .map(ChamadoResponse::from)
            .toList();
    }

    @GetMapping("/prioridade")
    public List<ChamadoResponse> filtrarPorPrioridade(@RequestParam String nivel) {
        Prioridade prioridade;
        try {
            prioridade = Prioridade.valueOf(nivel.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prioridade inválida: " + nivel);
        }

        return repository.findByPrioridadeOrderByIdAsc(prioridade).stream()
            .map(ChamadoResponse::from)
            .toList();
    }

    @GetMapping("/criticos")
    public List<ChamadoResponse> listarCriticos() {
        return repository.findByPrioridadeAndStatusNotOrderByIdAsc(Prioridade.ALTA, Status.RESOLVIDO).stream()
            .map(ChamadoResponse::from)
            .toList();
    }

    @GetMapping("/resumo")
    public ChamadoResumo resumo() {
        return new ChamadoResumo(
            repository.countByStatus(Status.ABERTO),
            repository.countByStatus(Status.EM_ANDAMENTO),
            repository.countByStatus(Status.RESOLVIDO),
            repository.count()
        );
    }

    @GetMapping("/busca")
    public List<ChamadoResponse> buscarPorTitulo(@RequestParam String texto) {
        return repository.findByTituloContainingIgnoreCaseOrderByIdAsc(texto).stream()
            .map(ChamadoResponse::from)
            .toList();
    }

    @PutMapping("/{id}")
    public ChamadoResponse atualizar(@PathVariable int id, @RequestBody ChamadoCreate body) {
        Chamado chamado = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        chamado.atualizar(
            body.titulo(),
            body.solicitante(),
            body.setor(),
            body.prioridade(),
            body.status() != null ? body.status() : chamado.getStatus()
        );

        return ChamadoResponse.from(repository.save(chamado));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable int id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        repository.deleteById(id);
    }
}
