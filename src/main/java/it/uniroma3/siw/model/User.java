package it.uniroma3.siw.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "users")
public class User {

	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

	@NotBlank(message = "Il nome è obbligatorio")
	private String name;

	@NotBlank(message = "Il cognome è obbligatorio")
	private String surname;

	@NotBlank(message = "L'email è obbligatoria")
	@Email(message = "Formato email non valido")
	@Column(unique = true)
	private String email;

	/** URL esterno (es. Google OAuth). Usato solo se imageData è null. */
	@Column(length = 2048)
	private String profilePictureUrl;

	@Column(columnDefinition = "bytea")
	private byte[] imageData;

	private String imageContentType;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getSurname() { return surname; }
	public void setSurname(String surname) { this.surname = surname; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getProfilePictureUrl() { return profilePictureUrl; }
	public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }
	public byte[] getImageData() { return imageData; }
	public void setImageData(byte[] imageData) { this.imageData = imageData; }
	public String getImageContentType() { return imageContentType; }
	public void setImageContentType(String imageContentType) { this.imageContentType = imageContentType; }
}