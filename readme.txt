Laborator 7 - interfata grafica JavaFX peste laboratorul 6 (necesita repository.type=DATABASE)

Rulare:
- ruleaza sql/schema.sql si sql/friend_requests.sql pe baza socialnetwork
- copiaza src/main/resources/config.example.properties in config.properties si pune parola reala
- ./gradlew run (clasa de start: gui.StartApplication)

Structura:
- gui: StartApplication (construieste service-urile prin RepositoryFactory), MessageAlert, GuiGuard (afiseaza exceptiile), Pager (Pagina x din y)
- gui.controller: MainController (utilizatori, prieteni, cereri primite), EditUserController (adaugare/modificare)
- src/main/resources/gui/view: main.fxml, edit-user.fxml
- utils.observer: Observable, Observer, Event, EventType; UserService si FriendRequestService sunt Observable, MainController este Observer
- CererePrietenie, FriendRequestStatus (PENDING, APPROVED, REJECTED), CererePrietenieDbRepository, FriendRequestService

Cereri de prietenie:
- se selecteaza utilizatorul curent in tabel, se alege invitatul in lista si se apasa Send request
- nu se trimite cerere catre sine, catre un prieten sau cand exista deja una PENDING intre cei doi
- doar destinatarul raspunde, o singura data; Approve salveaza prietenia, Reject doar schimba statusul
