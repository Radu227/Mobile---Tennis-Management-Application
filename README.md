# 🎾 Tennis Tournament Management System

O aplicație Full-Stack (Client-Server) dezvoltată pentru gestionarea eficientă a meciurilor și turneelor de tenis. Proiectul include o aplicație mobilă nativă de Android pentru utilizatori și un server robust REST API construit cu Spring Boot.

## 🛠️ Tehnologii Folosite

**Frontend (Client Android):**
* Limbaj: **Kotlin**
* Interfață: **XML** (ConstraintLayout, LinearLayout, ScrollView, RecyclerView)
* Arhitectură: Client-Server, utilizând **Retrofit** pentru apeluri de rețea HTTP și **Coroutines** pentru operațiuni asincrone.
* Design Patterns: Adapter Pattern (pentru afișarea dinamică a listelor).

**Backend (Server Java):**
* Limbaj: **Java 17+**
* Framework: **Spring Boot**
* Acces la date: **Spring Data JPA / Hibernate**
* Arhitectură: MVC (Model-View-Controller) / RESTful API.

**Baza de date:**
* **PostgreSQL** (Bază de date relațională).

---

## ✨ Funcționalități Implementate

### 🔑 Autentificare și Conturi (General)
* **Creare Cont și Logare:** Sistem de înregistrare și autentificare. Aplicația direcționează automat utilizatorul către dashboard-ul specific rolului său (Manager sau Jucător).
* **Deconectare (Logout):** Închiderea securizată a sesiunii curente și returnarea la ecranul de start, funcționalitate accesibilă direct din propriul profil.

### 👔 Rol Manager (Gestiune Administrație)
* **Vizualizare Meciuri (Feed):** Afișarea tuturor meciurilor programate într-o listă dinamică (`RecyclerView`).
* **Adăugare Meci (Create):** Formular cu validare pe client și pe server pentru adăugarea unui nou meci. Previne conflictele de orar și verifică existența ID-urilor de turneu și teren.
* **Modificare Meci (Update):** Popularea automată a datelor existente într-un formular pentru editarea rapidă a detaliilor (dată, oră, locuri disponibile, etc.).
* **Ștergere Meci (Delete):** Ștergerea sigură a unui meci din baza de date, cu un dialog de confirmare (`AlertDialog`) pentru a preveni acțiunile accidentale.
* **Adăugare Turneu:** Capacitatea de a crea turnee noi în sistem, cu validare împotriva numelor duplicate.
* **Legendă Dinamică (Progressive Disclosure):** Secțiuni de tip "Acordeon" (Expandable Views) pentru a vizualiza rapid ID-urile Turneelor și Terenurilor disponibile direct din ecranul principal.

### 🎾 Rol Jucător (Interacțiune și Profil)
* **Vizualizare Profil:** Afișarea detaliilor pentru orice jucător înregistrat în sistem (sistem de vizualizare publică a profilurilor).
* **Actualizare Poză de Profil:** Posibilitatea încărcării sau schimbării fotografiei de avatar. Această acțiune este restricționată și disponibilă exclusiv utilizatorului logat pe propriul profil.

---

## 🚀 Cum să rulezi proiectul local

Dacă dorești să testezi aplicația pe propriul calculator, urmează acești pași:

### 1. Baza de Date
* Asigură-te că ai instalat **PostgreSQL** și **pgAdmin**.
* Creează o bază de date nouă cu numele `Turneu_tenis`.
* (Opțional) Populează tabelul `terenuri` cu 2-3 înregistrări de test.

### 2. Backend (Spring Boot)
* Navighează în folderul `Backend-java/src/main/resources`.
* Redenumește fișierul `application.properties.example` în `application.properties`.
* Deschide fișierul și completează cu parola ta locală de PostgreSQL la secțiunea `spring.datasource.password=`.
* Deschide proiectul `Backend-java` în IntelliJ IDEA și rulează clasa principală. Serverul va porni pe `localhost:8080`. (Spring Boot va genera automat tabelele datorită setării `ddl-auto=update`).

### 3. Frontend (Android)
* Deschide folderul `Frontend-kotlin` în **Android Studio**.
* Așteaptă ca Gradle să sincronizeze dependențele.
* Pornește un emulator Android sau conectează un telefon fizic și rulează aplicația.
