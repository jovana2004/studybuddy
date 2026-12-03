# StudyBuddy

Android aplikacija za praćenje fokusiranih sesija učenja, organizovana po predmetima.

## Tehnologije
- Java
- Android SDK
- Room (SQLite) za lokalnu bazu
- MVVM arhitektura (ViewModel, LiveData, Repository)
- Foreground Service (TimerService)
- Volley (REST API)
- Material Design

## Funkcionalnosti
- Dodavanje i pregled predmeta
- Tajmer za fokusirane sesije učenja (foreground servis sa notifikacijama)
- Automatsko čuvanje završenih sesija u lokalnu bazu
- Praćenje ukupnog vremena učenja po predmetu
- Prikaz istorije sesija
- Dnevni citat (REST API) sa offline detekcijom
- Podešavanja trajanja sesije
- Podrška za telefone i tablete (dual-pane master-detail layout)

## Arhitektura
- `db/` — Room entiteti, DAO interfejsi, baza
- `subject/` — Activities, Fragments, Adapters, ViewModels
- `timer/` — Foreground servis za tajmer
- `StudyRepository.java` — Repozitorijum koji spaja DAO sloj

## Pokretanje
Projekat je razvijen u Android Studiju. Za pokretanje je potreban Android Studio (Electric Eel ili noviji) i emulator ili fizički uređaj sa API 24+.

## Autor
Jovana Stevanović
1. Kloniraj repozitorijum:
   ```bash
   git clone https://github.com/jovana2004/studybuddy.git
