package br.ufba.matc76.chamado.repository;

import br.ufba.matc76.chamado.model.Chamado;
import br.ufba.matc76.chamado.model.Prioridade;
import br.ufba.matc76.chamado.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChamadoRepository extends JpaRepository<Chamado, Integer> {

    List<Chamado> findAllByOrderByIdAsc();

    List<Chamado> findBySetorIgnoreCaseOrderByIdAsc(String nome);

    List<Chamado> findByPrioridadeOrderByIdAsc(Prioridade prioridade);

    List<Chamado> findByTituloContainingIgnoreCaseOrderByIdAsc(String texto);

    List<Chamado> findByPrioridadeAndStatusNotOrderByIdAsc(Prioridade prioridade, Status status);

    long countByStatus(Status status);
}
