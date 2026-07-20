package it.uniroma3.siw.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Set;

@Entity
public class Torneo {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank(message = "Il nome del torneo è obbligatorio")
    private String nome;

    @NotNull(message = "L'anno è obbligatorio")
    @Min(value = 1900, message = "Anno non valido (min 1900)")
    @Max(value = 2100, message = "Anno non valido (max 2100)")
    private Integer anno;

    @Column(columnDefinition = "TEXT")
    private String descrizione;

    @Column(columnDefinition = "bytea")
    private byte[] imageData;

    private String imageContentType;

    @ManyToMany
    @JoinTable(
        name = "torneo_squadra",
        joinColumns = @JoinColumn(name = "torneo_id"),
        inverseJoinColumns = @JoinColumn(name = "squadra_id")
    )
    private Set<Squadra> squadre;

    @OneToMany(mappedBy = "torneo", cascade = CascadeType.ALL)
    private Set<Partita> partite;

    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Integer getAnno() { return anno; }
    public void setAnno(Integer anno) { this.anno = anno; }
    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }
    public byte[] getImageData() { return imageData; }
    public void setImageData(byte[] imageData) { this.imageData = imageData; }
    public String getImageContentType() { return imageContentType; }
    public void setImageContentType(String imageContentType) { this.imageContentType = imageContentType; }
    public Set<Squadra> getSquadre() { return squadre; }
    public void setSquadre(Set<Squadra> squadre) { this.squadre = squadre; }
    public Set<Partita> getPartite() { return partite; }
    public void setSetPartite(Set<Partita> partite) { this.partite = partite; }
    
    // Per retrocompatibilità con altri metodi
    public void setPartite(List<Partita> partite) {
        this.partite = partite != null ? new java.util.HashSet<>(partite) : null;
    }
}
