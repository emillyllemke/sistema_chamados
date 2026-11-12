package br.com.sistemas.chamados.web.form;

import br.com.sistemas.chamados.entity.Prioridade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ChamadoForm {

    private Long id;

    @NotBlank(message = "Informe o título")
    @Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
    private String titulo;

    // A coluna "descricao" de Chamado usa o tamanho padrão do JPA (255).
    @NotBlank(message = "Descreva o problema")
    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    private String descricao;

    @NotNull(message = "Selecione a prioridade")
    private Prioridade prioridade;

    @NotNull(message = "Selecione o cliente")
    private Long clienteId;

    @NotNull(message = "Selecione a categoria")
    private Long categoriaId;

    private Long tecnicoId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Prioridade getPrioridade() { return prioridade; }
    public void setPrioridade(Prioridade prioridade) { this.prioridade = prioridade; }
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public Long getTecnicoId() { return tecnicoId; }
    public void setTecnicoId(Long tecnicoId) { this.tecnicoId = tecnicoId; }
}
