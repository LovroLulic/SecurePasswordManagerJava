# Secure Password Manager

A console password manager I'm building in Java to learn more about encryption and backend.
Still a work in progress, so don't keep your real passwords in it.

## What it does

- master password login (3 tries)
- add, view, edit and delete credentials
- search by website or username
- generates random 30 character passwords
- no duplicates
- saves everything to an encrypted file
- encrypted backup

## How it works

The AES key is made from your master password and a random salt, using PBKDF2 with 600,000 iterations.
All credentials are turned into JSON and encrypted with AES-256-GCM before they're saved. Every save uses a new IV.

If you forget the master password, there's no way to get your data back.

## Run it

You need Java 25 and Maven.

```bash
git clone https://github.com/LovroLulic/SecurePasswordManagerJava.git
cd SecurePasswordManagerJava/SecurePasswordManager
mvn compile exec:java -Dexec.mainClass=org.passmanager.Main
```

Or just open it in IntelliJ and run `Main`.
The first time you run it, it asks you to create a master password.

## TODO

- [ ] fix loading backups
- [ ] store the master password check separately from the AES key
- [ ] GUI
- [ ] database
- [ ] hide passwords and copy to clipboard
- [ ] password strength checker
