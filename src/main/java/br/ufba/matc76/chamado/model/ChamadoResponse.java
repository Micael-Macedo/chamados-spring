package br.ufba.matc76.chamado.model;

public record ChamadoResponse(
    Integer id,
    String titulo,
    String solicitante,
    String setor,
    Prioridade prioridade,
    Status status
) {
    public static ChamadoResponse from(Chamado chamado) {
        return new ChamadoResponse(
            chamado.getId(),
            chamado.getTitulo(),
            chamado.getSolicitante(),
            chamado.getSetor(),
            chamado.getPrioridade(),
            chamado.getStatus()
        );
    }
}
