package it.uniroma3.siw.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.List;

@Entity
public class Squadra {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank(message = "Il nome della squadra è obbligatorio")
    private String nome;

    @NotNull(message = "L'anno di fondazione è obbligatorio")
    @Min(value = 1600, message = "Anno non valido (min 1600)")
    private Integer annoFondazione;

    @NotBlank(message = "La città è obbligatoria")
    private String citta;

    @Column(columnDefinition = "bytea")
    private byte[] imageData;

    private String imageContentType;

    @OneToMany(mappedBy = "squadra", cascade = CascadeType.ALL)
    private List<Giocatore> giocatori;

    @ManyToMany(mappedBy = "squadre")
    private List<Torneo> tornei;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Integer getAnnoFondazione() { return annoFondazione; }
    public void setAnnoFondazione(Integer annoFondazione) { this.annoFondazione = annoFondazione; }
    public String getCitta() { return citta; }
    public void setCitta(String citta) { this.citta = citta; }
    public byte[] getImageData() { return imageData; }
    public void setImageData(byte[] imageData) { this.imageData = imageData; }
    public String getImageContentType() { return imageContentType; }
    public void setImageContentType(String imageContentType) { this.imageContentType = imageContentType; }
    public List<Giocatore> getGiocatori() { return giocatori; }
    public void setGiocatori(List<Giocatore> giocatori) { this.giocatori = giocatori; }
    public List<Torneo> getTornei() { return tornei; }
    public void setTornei(List<Torneo> tornei) { this.tornei = tornei; }
}
