# Event Management App

A console app for a community center. Staff create events such as workshops, meetups and trainings, register participants and invite them. Participants accept or decline. The app makes sure nobody is invited twice to the same event, and that an event never gets more accepted participants than its capacity.

Built with Java 26, Maven, MySQL and JDBC.

## Setup

1. Start MySQL. With the course's Docker container:
   ```
   docker start my-mysql
   ```
2. Create the database and its tables from `schema.sql` (PowerShell, in the project folder):
   ```
   Get-Content schema.sql | docker exec -i my-mysql mysql -uroot -proot
   ```
3. The app logs in as `root` with the password `root`. If your MySQL uses something else, change `USER` and `PASSWORD` in `DatabaseConnection`.
4. Open the project in IntelliJ and run `Main`.

## Using the app

The menu has these options:

1. Register a participant. Leave the organization empty for an individual.
2. Show all participants.
3. Create an event. Dates are typed like `2026-12-10 18:00`.
4. Show upcoming events, soonest first.
5. Invite a participant to an event.
6. Accept or decline an invitation.
7. Show the invitations for an event, grouped by status (ACCEPTED is the attendance list), with the available spots.
8. Show the events a participant is invited to.
9. Delete an event, together with its invitations.

## How it is built

- `model`: the classes from the scenario. `Participant` is abstract, and `Individual` and `Representative` extend it.
- `db`: `DatabaseConnection` opens connections to MySQL.
- `dao`: one DAO (Data Access Object) per table. A DAO turns objects into rows (INSERT, UPDATE, DELETE) and rows back into objects (SELECT).
- `service`: `EventService` holds the rules (no duplicate invitations, no overbooking, one participant per email address) and uses streams to filter, sort and count.
- `ui`: `Menu` reads the user's choices, asks `EventService` to carry them out and prints the results.

## Class diagram

```mermaid
classDiagram
    class Event {
        - id: int
        - title: String
        - description: String
        - startTime: LocalDateTime
        - endTime: LocalDateTime
        - location: String
        - capacity: int
        + describe() String
    }
    class Participant {
        <<abstract>>
        - id: int
        - name: String
        - email: String
        + describe() String*
    }
    class Individual {
        + describe() String
    }
    class Representative {
        - organization: String
        + describe() String
    }
    class Invitation {
        - id: int
        - event: Event
        - participant: Participant
        - status: InvitationStatus
        + describe() String
    }
    class InvitationStatus {
        <<enumeration>>
        PENDING
        ACCEPTED
        DECLINED
    }
    class DatabaseConnection {
        + getConnection() Connection$
    }
    class ParticipantDao {
        + save(participant) void
        + findAll() List~Participant~
    }
    class EventDao {
        + save(event) void
        + findAll() List~Event~
        + delete(event) void
    }
    class InvitationDao {
        + save(invitation) void
        + updateStatus(invitation) void
        + findByEvent(event) List~Invitation~
        + findByParticipant(participant) List~Invitation~
    }
    class EventService {
        + registerParticipant(participant) void
        + allParticipants() List~Participant~
        + findParticipant(id) Participant
        + createEvent(event) void
        + allEvents() List~Event~
        + upcomingEvents() List~Event~
        + findEvent(id) Event
        + deleteEvent(event) void
        + invite(event, participant) Invitation
        + invitationsFor(event) List~Invitation~
        + findInvitation(event, id) Invitation
        + respond(invitation, answer) void
        + invitationsWithStatus(event, status) List~Invitation~
        + availableSpots(event) int
        + invitationsOf(participant) List~Invitation~
    }
    class Menu {
        + run() void
    }
    Participant <|-- Individual
    Participant <|-- Representative
    Invitation --> Event : for
    Invitation --> Participant : sent to
    Invitation --> InvitationStatus : has
    Menu --> EventService : uses
    EventService --> ParticipantDao : uses
    EventService --> EventDao : uses
    EventService --> InvitationDao : uses
    ParticipantDao ..> DatabaseConnection : connects with
    EventDao ..> DatabaseConnection : connects with
    InvitationDao ..> DatabaseConnection : connects with
```
