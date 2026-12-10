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