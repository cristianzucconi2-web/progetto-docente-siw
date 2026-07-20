package it.uniroma3.siw.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

@Entity
public class Partita {

    public enum StatoPartita { SCHEDULED, PLAYED, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotNull(message = "La data e l'ora sono obbligatorie")
    private LocalDateTime dataOra;

    @NotBlank(message = "Il luogo è obbligatorio")
    private String luogo;

    private Integer goalsHome;
    private Integer goalsAway;

    @NotNull(message = "Lo stato è obbligatorio")
    @Enumerated(EnumType.STRING)
    private StatoPartita stato;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Squadra teamHome;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Squadra teamAway;

    @ManyToOne(optional = false)
    private Torneo torneo;

    @ManyToOne(fetch = FetchType.LAZY)
    private Arbitro arbitro;

    @OneToMany(mappedBy = "partita", cascade = CascadeType.ALL)
    private List<Commento> commenti;
    
    public Partita() {
        this.stato = StatoPartita.SCHEDULED;
    }

    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getDataOra() { return dataOra; }
    public void setDataOra(LocalDateTime dataOra) { this.dataOra = dataOra; }
    public String getLuogo() { return luogo; }
    public void setLuogo(String luogo) { this.luogo = luogo; }
    public Integer getGoalsHome() { return goalsHome; }
    public void setGoalsHome(Integer goalsHome) { this.goalsHome = goalsHome; }
    public Integer getGoalsAway() { return goalsAway; }
    public void setGoalsAway(Integer goalsAway) { this.goalsAway = goalsAway; }
    public StatoPartita getStato() { return stato; }
    public void setStato(StatoPartita stato) { this.stato = stato; }
    public Squadra getTeamHome() { return teamHome; }
    public void setTeamHome(Squadra teamHome) { this.teamHome = teamHome; }
    public Squadra getTeamAway() { return teamAway; }
    public void setTeamAway(Squadra teamAway) { this.teamAway = teamAway; }
    public Torneo getTorneo() { return torneo; }
    public void setTorneo(Torneo torneo) { this.torneo = torneo; }
    public Arbitro getArbitro() { return arbitro; }
    public void setArbitro(Arbitro arbitro) { this.arbitro = arbitro; }
    public List<Commento> getCommenti() { return commenti; }
    public void setCommenti(List<Commento> commenti) { this.commenti = commenti; }
}