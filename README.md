# Laborator 7 - interfata grafica JavaFX

Peste laboratorul 6. Necesita `repository.type=DATABASE`.

## Rulare

1. Ruleaza `sql/schema.sql` si `sql/friend_requests.sql` pe baza `socialnetwork`.
2. Copiaza `src/main/resources/config.example.properties` in `config.properties` si pune parola reala.
3. Porneste aplicatia:

```
./gradlew run
```

Clasa de start: `gui.StartApplication`.

## Structura

- `gui`: `StartApplication` (construieste service-urile prin `RepositoryFactory`), `MessageAlert`, `GuiGuard` (afiseaza exceptiile), `Pager` (Pagina x din y)
- `gui.controller`: `MainController` (utilizatori, prieteni, cereri primite), `EditUserController` (adaugare/modificare)
- `src/main/resources/gui/view`: `main.fxml`, `edit-user.fxml`
- `utils.observer`: `Observable`, `Observer`, `Event`, `EventType`; `UserService` si `FriendRequestService` sunt `Observable`, `MainController` este `Observer`
- `CererePrietenie`, `FriendRequestStatus` (`PENDING`, `APPROVED`, `REJECTED`), `CererePrietenieDbRepository`, `FriendRequestService`

## Cereri de prietenie

- Se selecteaza utilizatorul curent in tabel, se alege invitatul in lista si se apasa **Send request**.
- Nu se trimite cerere catre sine, catre un prieten sau cand exista deja una `PENDING` intre cei doi.
- Doar destinatarul raspunde, o singura data. **Approve** salveaza prietenia, **Reject** doar schimba statusul.
