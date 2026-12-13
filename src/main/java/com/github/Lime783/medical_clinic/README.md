jakie metody Lombok generuje dla buildera pacjenta i jak to sprawdzić bez zaglądania do kodu Lomboka

Trzeba użyc javap -p 'ścieżka/do/klasy/z/builderem\$Builder'  
U mnie javap -p 'target/classes/com/github/Lime783/medical_clinic/patient/Patient$PatientBuilder'

``` java
public class com.github.Lime783.medical_clinic.patient.Patient$PatientBuilder {
private java.lang.String email;
private java.lang.String password;
private java.lang.String idCardNo;
private java.lang.String firstName;
private java.lang.String lastName;
private java.lang.String phoneNumber;
private java.time.LocalDate birthday;
com.github.Lime783.medical_clinic.patient.Patient$PatientBuilder();
public com.github.Lime783.medical_clinic.patient.Patient$PatientBuilder email(java.lang.String);
public com.github.Lime783.medical_clinic.patient.Patient$PatientBuilder password(java.lang.String);
public com.github.Lime783.medical_clinic.patient.Patient$PatientBuilder idCardNo(java.lang.String);
public com.github.Lime783.medical_clinic.patient.Patient$PatientBuilder firstName(java.lang.String);
public com.github.Lime783.medical_clinic.patient.Patient$PatientBuilder lastName(java.lang.String);
public com.github.Lime783.medical_clinic.patient.Patient$PatientBuilder phoneNumber(java.lang.String);
public com.github.Lime783.medical_clinic.patient.Patient$PatientBuilder birthday(java.time.LocalDate);
public com.github.Lime783.medical_clinic.patient.Patient build();
public java.lang.String toString();
}
```

(1) skąd MapStruct wie, co przepisać, gdy nic nie konfigurujesz;

MapStruct w czasie kompilacji pisze kod, który przepisuje pola o tych samych nazwach w modelu i toDto lub odpowiednich
commandów.

(2) po co procesor adnotacji i co dzieje się w czasie kompilacji;

By adnotacje cokolwiek robiły, bo np. Lombok nie działa w trakcie uruchomienia aplikacji, tylko w trakcie kompilacji. \
W trakcie kompilacji kompilator czyta adnotacje w kodzie i dopisuje metody do powstającej klasy

(3) czemu w pomie są dwa wpisy MapStructa, mapstruct i mapstruct-processor;

dependency org.mapstruct:mapstruct daje adnotacje, a mapstruct-processor w annotationProcessorPaths pisze kod.

(4) gdzie lądują wygenerowane mappery i dlaczego tam;

W osobnej klasie by spring boot zrobił z mappera beana do wstrzykiwania

(5) jak skonfigurować mapowanie, gdy domyślne nie pasuje (@Mapping z target, source i kropką w source);

``` java
@Mapping(target = "available",
         source = "stock",
         qualifiedByName = "inStock")
```

target to pole wyniku, source to pole źródła, a ewentualna kropka w source sięga do pola danego obiektu w środku (np.
source = "book.title")

(6) jak policzyć pole, którego źródło nie ma (@Named z qualifiedByName)

``` java
@Named("inStock")
    default boolean inStock(int stock) {
        return stock > 0;
    }
```

W qualifiedByName z pytania 5 wstawić nazwę metody z adnotacji @Named, która policzy brakującą wartość dla danego pola

# VLAD 1:1

Wg Vlada lepiej jest zawsze stosować mapsId zamiast wymyślać osobne id dla klucza głównego właściciela relacji by
indeksacja kolumn przebiegała dwukrotnie szybciej + klasycznym podejściem nie da się zrobić prawdziwego FetchType.LAZY
bez użycia @LazyToOne(LazyToOneOption.NO_PROXY)

# VLAD 1:M

Wg Vlada najlepiej jest używać gdzie się da ManyToOne, a OneToMany dodawać jedynie gdzie to jest rzeczywiście wymagane.
Zamiast przechowywać kolekcje w rodzicu to często lepiej jest napisać odpowiednie query które szybciej fetchuje
potrzebne dane.
Gdy już bardzo chcemy mieć też OneToMany to wszelkie zmiany stanów lepiej robić po stronie Many, jako że Hibernate wtedy
nie generuje duplikatów w pytaniach do sql

# VLAD M:N

Wg Vlada trzeba zawsze pamiętać, by wszelkie operacje na encjach w relacjach M:N posiadały metody,
które zmienią obie encje na raz, by uniknąć rozsynchronizowania w danych (Dodając tag do postu trzeba jednocześnie dodać
post do tagu).
Używając listy, podczas usuwania tagu z konkretnego postu usuwa wszystkie tagi, a potem ponownie insertuje te, które
miały zostać.
Przy secie nie ma takiego problemu przez co powinien on być domyślnym wyborem.

# VLAD M:1

Wg Vlada zawsze pamiętać, by ustawić FetchType.LAZY, bo defaultowo jest eager a to prowadzi do 1+N problemu.
Chcąc ustawić dziecku wartość klucza obcego, lepiej na rodzicu nie używać findById, tylko getReferenceById, to wtedy nie
wykonuje się niepotrzebny SELECT, tylko od razu insert
Fetchując dziecko i rodzica warto użyć join fetch, wtedy z dwóch selectów zrobi się jeden

# VLAD M:N WITH EXTRA CHEESE

Wg Vlada chcąc mieć dodatkowe informacje w tabeli pośredniczącej w relacji M:N najlepszym rozwiązaniem jest zrobić to
poprzez dwie bidirectional relacje OneToMany.
Wyjątkiem jest, jeśli nie potrzebujemy w ogóle mieć dostępu obu encji do siebie nawzajem, wtedy jeden bidirectional i
jeden unidirectional gwarantuje jednego SELECTA przy usuwaniu.

# MED-26

## Before race condition

docker compose exec postgres psql -U medical-clinic -d medical-clinic -c 'SELECT * FROM appointments'

### (default appointment)

| ID | Start Time | End Time | Doctor ID | Patient ID |
|---|---|---|---|---|
| `12345678-0eae-49e9-9e82-ec58423626df` | `2030-01-09 09:00:00` | `2030-01-09 12:00:00` | `001e155b-0eae-49e9-9e82-ec58423626df` | `e774c912-a4e4-4c95-8ce2-7fcefd74bbd2` |

## After race condition

docker compose exec postgres psql -U medical-clinic -d medical-clinic -c 'SELECT * FROM order_attempt_log'

| ID | Created At | Doctor ID | Outcome | Patient ID |
|---|---|---|---|---|
| `c21ff006-de15-4452-b25c-3b18544482b1` | `2026-12-10 23:25:05.032089` | `001e155b-0eae-49e9-9e82-ec58423626df` | `APPOINTMENT_OVERLAPS` | `5c3170c2-08e3-4108-9eda-ef18c75c9d3b` |

docker compose exec postgres psql -U medical-clinic -d medical-clinic -c 'SELECT * FROM appointments'


### (default appointment + one raced for)

| ID | Start Time | End Time | Doctor ID | Patient ID |
|---|---|---|---|---|
| `12345678-0eae-49e9-9e82-ec58423626df` | `2030-01-09 09:00:00` | `2030-01-09 12:00:00` | `001e155b-0eae-49e9-9e82-ec58423626df` | `e774c912-a4e4-4c95-8ce2-7fcefd74bbd2` |
| `b89175bf-c3fc-4997-ace8-16adb49b08f9` | `2030-01-09 12:00:00` | `2030-01-09 13:00:00` | `001e155b-0eae-49e9-9e82-ec58423626df` | `e774c912-a4e4-4c95-8ce2-7fcefd74bbd2` |

# Vlad ACID

Vlad opisuje każdą z liter w skrócie ACID\
A - atomowość - wykonuje się wszystko albo nic\
C - consistency - każde ograniczenie jest spełnione w każdym momencie\
I - izolacja - transakcje są od siebie niezależne
D - durability - dane po transakcji są z pewnością zapisane w bazie

Jest to z reguły "poprawne" podejście by uzyskać 100% success rate, ale wtedy tracimy mocno na wydajności, przez co jest takie coś jak poziomy izolacji\
READ_UNCOMMITTED\
READ_COMMITTED\
REPEATABLE_READ\
SERIALIZABLE\
Każdy z nich jest "mniej luźny" od poprzednika rozwiązując przy tym inne problemy

READ_COMMITTED rozwiązuje problem dirty read, czyli transakcja 1 nie może przeczytać zmian transakcji 2 zanim ta ich nie zacommituje

REPEATABLE_READ sprawia, że dana transakcja czytając to samo pole 2 razy na pewno zobaczy tą samą wartość

SERIALIZABLE niweluje problem fantomowy, który polega na tym, że dana transakcja zczytując pasujące wiersze pod zapytanie będzie pracować na nieaktualnych danych,
bo inna transakcja w tym czasie dołoży kolejny wiersz

# Vlad Transactional

@Transactional należy używać w serwisie, a gdy dana funkcja łączy ze sobą operacje związane z bazą danych jak i poza nią to najlepiej zaczynać transakcję jak najpóźniej.
Propagation.NEVER sprawia, że dana operacja nigdy nie ruszy z poziomu transakcji.
Vlad zaleca ustawienie flagi read-only na true na poziomie klasy i zmieniać ją odpowiednio na konkretnych metodach, czyli na odwrót niż jest defaultowo.

# Vlad open session in view

Open Session in View to antywzorzec, bo przenosi odpowiedzialność za pobieranie danych z warstwy serwisowej na warstwę widoku.
Dla operacji do odczytu lepiej stosować DTO niż całe encje, bo pozwala to na pobranie jedynie potrzebnych danych.
Open Session in View powoduje np. robienie większej ilości zapytań niż jest to potrzebne, czy inicjalizowanie dłuższych połączeń z bazą.
Open Session in View to jedynie plaster na problem który w ogóle nie powinien istnieć.

# Vlad optymistycznie vs Vlad pesymistycznie

Optymistyczne i pesymistyczne locki rozwiązują problem "znikającego update'u", czyli gdy 2 transakcje w tym samym czasie chcą wykonać operacje
na tych samych danych i w ten sposób dochodzi do konfliktu np. negatywnego salda na koncie bankowym.

Optymistyczny lock pozwala obu operacjom wykonywać się na raz, ale na koniec sprawdzają czy wersja obiektu dalej się sprawdza, jeśli tak to podbijają ją oraz wprowadzają swoje zmiany,
a jeśli nie to robi się rollback

Pesymistyczny lock jest bardziej bezpośredni, gdy dana transakcja wykonuje operacje na danym obiekcie to go po prostu blokuje dla siebie aż nie skończy

Obecnie częściej korzysta się z pierwszego podejścia, jako że zachowuje standard ACID używając MVCC (Multi-Version Concurrency Control), 
niemniej pesymistyczne locki również znajdują swoje zastosowanie tam, gdzie koszt ponownego wykonania operacji jest duży

# Vlad lost update anomaly

Lost update polega na tym, gdy 2 transakcje chcą w tym samym czasie zaaktualizować daną kolumnę w encji i jedna ze zmian zostaje nadpisana przez drugą.
Są na to 3 rozwiązania. 

Użyć repeatable read, który abortuje daną transakcję gdy poprzednia zacommitowała zmiany.
Użyć klauzuli SELECT FOR UPDATE w obu transakcjach jednocześnie, wtedy podczas UPDATE transakcja uzyskuje write locka, który sprawia że druga transakcja zobaczy dane dopiero po zmianach.
Zastosować optimistic locka, który podbije wersje, dzięki czemu druga transakcja zobaczy, że zanim zdążyła wprowadzić swoje zmiany to inna transakcja zdążyła przed nią wprowadzić już swoje.