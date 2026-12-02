# Event Management App

A console app for a community center. Staff create events such as workshops, meetups and trainings, register participants and invite them. Participants accept or decline. The app makes sure nobody is invited twice to the same event, and that an event never gets more accepted participants than its capacity.

Built with Java, Maven, MySQL and JDBC.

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
    }
    class InvitationStatus {
        <<enumeration>>
        PENDING
        ACCEPTED
        DECLINED
    }
    class EventService {
        + registerParticipant(participant) void
        + createEvent(event) void
        + invite(event, participant) Invitation
        + respond(invitation, answer) void
        + upcomingEvents() List~Event~
        + attendanceList(event) List~Participant~
    }
    Participant <|-- Individual
    Participant <|-- Representative
    Invitation --> Event : for
    Invitation --> Participant : sent to
    Invitation --> InvitationStatus : has
    EventService ..> Event : creates
    EventService ..> Participant : registers
    EventService ..> Invitation : sends and updates
```