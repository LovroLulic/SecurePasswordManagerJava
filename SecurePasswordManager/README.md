# Secure Password Manager

Konzolna Java aplikacija za spremanje lozinki na vlastitom računalu. Podaci se kriptiraju ključem izvedenim iz master lozinke.

> **Status:** u razvoju. Projekt je napravljen za učenje i nije namijenjen čuvanju stvarnih lozinki.

## Mogućnosti

- Prijava master lozinkom (najmanje 8 znakova, najviše 3 pokušaja)
- Dodavanje, pregled, uređivanje i brisanje podataka za prijavu
- Pretraživanje po web stranici ili korisničkom imenu, i po dijelu naziva
- Generator nasumičnih lozinki od 30 znakova
- Sprječavanje duplikata (ista stranica i korisničko ime)
- Kriptirana sigurnosna kopija

## Sigurnost

| Dio | Rješenje |
| --- | --- |
| Izvođenje ključa | PBKDF2 (HMAC-SHA256), 600 000 iteracija |
| Salt | 16 nasumičnih bajtova |
| Enkripcija | AES-256 u GCM načinu rada |
| IV | 12 nasumičnih bajtova, novi pri svakom spremanju |
| Nasumične vrijednosti | `SecureRandom` |

Pri prijavi se iz master lozinke i salta izvodi AES ključ. Popis lozinki pretvara se u JSON i cijeli kriptira prije zapisivanja na disk. GCM uz tajnost provjerava i jesu li podaci mijenjani, pa se oštećena ili izmijenjena datoteka ne može otvoriti.

Master lozinka se nigdje ne sprema u čitljivom obliku. Ako se zaboravi, podaci se ne mogu vratiti.

## Tehnologije

- Java 25
- Maven
- [org.json](https://github.com/stleary/JSON-java)

## Pokretanje

Potrebni su JDK 25 i Maven.

```bash
git clone https://github.com/LovroLulic/SecurePasswordManager.git
cd SecurePasswordManager
mvn compile exec:java -Dexec.mainClass=org.passmanager.Main
```

Projekt se može otvoriti i u IntelliJ IDEA te pokrenuti preko klase `Main`. Pri prvom pokretanju aplikacija traži izradu master lozinke.

## Struktura

```text
src/main/java
├── org/passmanager/Main.java           izbornik i prijava
├── Entity/Credentials.java             podaci za jednu prijavu
├── Generator/PasswordGenerator.java    generiranje lozinki
└── Manager
    ├── EncryptionManager.java          PBKDF2 i AES-GCM
    ├── FileManager.java                spremanje, učitavanje i backup
    ├── MasterPasswordManager.java      izrada i provjera master lozinke
    └── PasswordManager.java            rad s popisom lozinki
```

## U planu

- [ ] Grafičko sučelje
- [ ] Baza podataka
- [ ] Skrivanje lozinki i kopiranje u međuspremnik
- [ ] Provjera jačine lozinke

## Autor

Lovro Lulić, student programskog inženjerstva na TVZ-u
