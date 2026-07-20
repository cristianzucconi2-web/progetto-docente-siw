package it.uniroma3.siw.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
public class Commento {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank(message = "Il testo del commento non può essere vuoto")
    @Size(max = 2000, message = "Il commento non può superare i 2000 caratteri")
    @Column(columnDefinition = "TEXT")
    private String testo;
    private LocalDateTime timestamp;

    /** URL esterno (es. link diretto). Usato solo se mediaData è null. */
    @Column(length = 2048)
    private String mediaUrl;

    @Column(columnDefinition = "bytea")
    private byte[] mediaData;

    private String mediaContentType;

    @ManyToOne
    private User autore;

    @ManyToOne
    private Partita partita;

    @PrePersist
    protected void onCreate() {
        this.timestamp = LocalDateTime.now();
    }

    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTesto() { return testo; }
    public void setTesto(String testo) { this.testo = testo; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public String getMediaUrl() { return mediaUrl; }
    public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }
    public byte[] getMediaData() { return mediaData; }
    public void setMediaData(byte[] mediaData) { this.mediaData = mediaData; }
    public String getMediaContentType() { return mediaContentType; }
    public void setMediaContentType(String mediaContentType) { this.mediaContentType = mediaContentType; }
    public User getAutore() { return autore; }
    public void setAutore(User autore) { this.autore = autore; }
    public Partita getPartita() { return partita; }
    public void setPartita(Partita partita) { this.partita = partita; }
}
