Laborator 5 - datele se pastreaza intr-o baza de date PostgreSQL. Functionalitatile sunt cele de la laboratorul 4 (acelasi meniu si aceleasi mesaje).

Rulare:
- creeaza baza de date socialnetwork, apoi ruleaza sql/schema.sql (tabelele users si friendships)
- copiaza src/main/resources/config.example.properties in src/main/resources/config.properties si pune parola reala (config.properties este in .gitignore)
- Gradle: ./gradlew run --console=plain (din folderul proiectului)
- driverul org.postgresql:postgresql:42.7.7 este in build.gradle.kts
- tipul de stocare (DATABASE, FILE sau MEMORY) se schimba doar din repository.type din config.properties; db.url, db.user si db.password se citesc tot de acolo si ajung la repository-uri prin RepositoryFactory

Baza de date (sql/schema.sql):
- users(id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, first_name, last_name)
- friendships(id1, id2, friends_from TIMESTAMP, PRIMARY KEY (id1, id2), CHECK (id1 < id2)), id1 si id2 sunt chei straine catre users(id)

ON DELETE CASCADE sau stergere explicita in service:
- am ales ambele, cu roluri diferite. Schema are ON DELETE CASCADE, deci baza de date nu poate ramane cu prietenii care arata spre un utilizator sters, indiferent cine o foloseste (alt client, pgAdmin). UserService.removeUser sterge in continuare prieteniile explicit prin FriendshipService.removeAllOf, pentru ca repository-urile MEMORY si FILE nu au chei straine si altfel ar ramane prietenii orfane
- fara CASCADE, stergerea unui utilizator cu prieteni ar esua cu o incalcare de cheie straina

Id generat de baza de date:
- UserService.addUser nu mai calculeaza id-ul (nextId a fost scos): creeaza User cu id null si apeleaza userRepository.save
- Repository.save intoarce acum entitatea salvata. UtilizatorDbRepository face INSERT doar cu first_name si last_name, cere cheile generate (RETURN_GENERATED_KEYS) si intoarce un User nou cu id-ul primit. ConsoleUI afiseaza acest id
- User are id final, de aceea se intoarce o copie. Un id dat de apelant este ignorat la INSERT (coloana este GENERATED ALWAYS)
- pentru MEMORY si FILE, id-ul lipsa este dat de repository (hook-ul assignId din InMemoryRepository, cu cel mai mare id + 1), deci regula "id-ul il da stocarea" este la fel pentru toate tipurile. Se foloseste UtilizatorMemoryRepository pentru MEMORY
- UserValidator nu mai cere id (la save nu exista inca). Pentru update, repository-urile cer id nenul (IllegalArgumentException)
- identity nu refoloseste id-urile: dupa stergerea utilizatorului 3, urmatorul primeste 4

Repository-uri JDBC:
- conexiunea se obtine cu DriverManager.getConnection(url, user, password) la fiecare operatie; Connection, PreparedStatement si ResultSet se inchid in try-with-resources
- toate interogarile folosesc PreparedStatement cu ?, nimic nu se concateneaza in SQL
- delete foloseste DELETE ... RETURNING, deci stergerea si citirea entitatii sterse sunt o singura instructiune
- contractul Repository (ca la laboratorul 4): delete cu id null -> IllegalArgumentException; delete pentru id inexistent -> EntityNotFoundException cu entitatea stearsa intoarsa la succes; update intoarce null cand a modificat randul si intoarce entitatea primita cand id-ul nu exista (decis din executeUpdate() == 0 la DB, din containsKey la MEMORY si FILE); UserService.updateUser si FriendshipService.updateFriendship transforma aceasta intoarcere in EntityNotFoundException, deci utilizatorul vede acelasi mesaj ca inainte; validarea ruleaza inainte de save si update

Exceptii (SqlExceptionTranslator):
- SQLException se impacheteaza in RepositoryException cu cauza originala. Mesajul depinde de SQLState: 08xxx (server oprit) "the database is not reachable, check that the server is running", 23503 cheie straina, 23505 duplicat, 23514 CHECK, 23502 NOT NULL, altfel "database error (stare)"
- ConsoleUI prinde SocialNetworkException si afiseaza doar mesajul, fara stack trace. Nu exista catch gol si nu exista catch (Exception)

Validarea numelor:
- UserValidator nu mai accepta doar litere: numele trebuie sa fie nenul si fara caractere de control (cerinta demonstratiei, un nume cu '); DROP TABLE users; -- se salveaza ca text). Regula de 50 de caractere este tot in UserValidator. Securitatea vine din PreparedStatement, nu din validare

Demonstratie la predare:
1. pornit PostgreSQL, rulat schema.sql, repository.type=DATABASE
2. meniu 1 (adaugare), 2 (modificare): adaugat utilizatori, id-ul afisat vine din baza de date; verificat in pgAdmin (SELECT * FROM users, friendships)
3. meniu 4 / 5 / 3 / 6: adaugare prietenie, modificare data prieteniei, stergere utilizator (prieteniile dispar), stergere prietenie
4. repornit aplicatia: datele sunt in continuare acolo
5. schimbat repository.type in FILE, apoi MEMORY, repornit
6. oprit serverul: meniul afiseaza "Cannot read the users: the database is not reachable, ..."
7. adaugat utilizatorul cu prenumele X si numele '); DROP TABLE users; -- : apare in tabela users ca text, tabela nu este stearsa

Git: nu este initializat in acest folder. Pentru versionare: git init, git add ., git commit

Laborator 6 - paginare (doar pentru repository.type=DATABASE)
- util.paging: Pageable(pageNumber, pageSize) si Page<E>(elementsOnPage, totalNumberOfElements). Pageable arunca IllegalArgumentException pentru pageNumber < 0 sau pageSize <= 0, deci UserService.getPage si FriendshipService.getFriendsPage o propaga
- PagingRepository<ID, E> extends Repository<ID, E> cu Page<E> findAllOnPage(Pageable); UtilizatorDbRepository o implementeaza cu ORDER BY id LIMIT ? OFFSET ? si count(*) pe aceeasi conexiune
- PrietenieDbRepository.findFriendsOnPage(Long userId, Pageable): un singur SELECT cu JOIN users si id1 = ? OR id2 = ?, paginat in SQL, plus count(*) pe aceeasi conexiune
- o pagina dupa ultima intoarce pagina goala (cu totalul corect); ConsoleUI se muta singur pe ultima pagina
- marimea paginii: paging.page.size din config.properties (implicit 5)
- meniu 7 (utilizatori), 8 (prietenii) si 11 (prietenii unui utilizator): n = urmatoarea, p = precedenta, q = inapoi, afiseaza "Page x of y". Pentru MEMORY si FILE meniul 7, 8 si 11 afiseaza lista completa, fara pagini
- demonstratie: navigare, adaugare/stergere utilizator (meniu 1/3) si reintrare in meniu 7 pentru numarul actualizat de pagini, meniu 11 pentru un utilizator fara prieteni
