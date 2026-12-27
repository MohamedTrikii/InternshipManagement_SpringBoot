package spring.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Classe mère des étudiants et des enseignants : attributs communs et compte pour s'authentifier.
// L'administrateur est une "Personne" ayant le rôle ADMIN.
// JOINED : une table "personne", complétée par les tables "etudiant" et "enseignant"
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class Personne
{
	@Id
	@GeneratedValue
	protected Long id;

	@NotNull // interdire une valeur null
	@Size(min=2, max=50) // spécifier la taille acceptée
	@Column(length = 50)
	protected String nom;

	@NotNull
	@Size(min=2, max=50)
	@Column(length = 50)
	protected String prenom;

	@Size(max=50, message="50 caractères au maximum")
	@Column(length = 50)
	protected String email;

	@Size(max=20, message="20 caractères au maximum")
	@Column(length = 20)
	protected String telephone;

	// login, unique pour toutes les personnes
	@Size(min=3, max=80)
	@Pattern(regexp="[A-Za-z0-9._-]*", message="lettres, chiffres, point, tiret et _ seulement")
	@Column(length = 80, unique = true)
	protected String username;

	@Size(min=3, max=80)
	@Column(length = 80)
	protected String password;

	// false pour désactiver le compte
	protected boolean actived;

	// ADMIN, ENSEIGNANT ou ETUDIANT
	@Column(length = 20)
	protected String role;

	public Personne() {
		super();
	}

	public Personne(String nom, String prenom, String email, String telephone) {
		super();
		this.nom = nom;
		this.prenom = prenom;
		this.email = email;
		this.telephone = telephone;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public String getPrenom() {
		return prenom;
	}

	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTelephone() {
		return telephone;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public boolean isActived() {
		return actived;
	}

	public void setActived(boolean actived) {
		this.actived = actived;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	// le mot de passe n'est pas affiché
	@Override
	public String toString() {
		return "Personne [id=" + id + ", nom=" + nom + ", prenom=" + prenom + ", email=" + email + ", telephone="
				+ telephone + ", username=" + username + ", role=" + role + "]";
	}
}
