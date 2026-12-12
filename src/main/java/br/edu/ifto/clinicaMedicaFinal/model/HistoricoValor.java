package br.edu.ifto.clinicaMedicaFinal.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class HistoricoValor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "medico_id", nullable = false)
    private Medico medico;

    @Column(nullable = false)
    private BigDecimal valor;

    @Column(nullable = false)
    private LocalDateTime dataInicioVigencia;

    private LocalDateTime dataFimVigencia;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Medico getMedico() { return medico; }
    public void setMedico(Medico medico) { this.medico = medico; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public LocalDateTime getDataInicioVigencia() { return dataInicioVigencia; }
    public void setDataInicioVigencia(LocalDateTime dataInicioVigencia) { this.dataInicioVigencia = dataInicioVigencia; }
    public LocalDateTime getDataFimVigencia() { return dataFimVigencia; }
    public void setDataFimVigencia(LocalDateTime dataFimVigencia) { this.dataFimVigencia = dataFimVigencia; }
}