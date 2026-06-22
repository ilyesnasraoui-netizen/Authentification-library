# Authentication Library — Software Architecture Diagrams

This folder contains the UML diagrams designed for the Authentication Library, based on the requirements defined in the SRS (`hands_on_2`).

## Class Diagram (`diagram_class/`)

**class_diagram.png** — Static structure of the system: an abstract `User` class with `Member` and `Administrator` subclasses, the `Role` enum, and the `AuthSystem` service that implements the core requirements (REQ-F-01 to REQ-F-14).

## Sequence Diagrams (`diagram_sequence/`)

- **sd1_register.png** — Member registration: validates email uniqueness, hashes the password, and creates the account (REQ-F-01 to REQ-F-03).
- **sd2_login.png** — Login flow: verifies credentials, tracks failed attempts, and resets the counter on success (REQ-F-04 to REQ-F-06).
- **sd3_account_lockout.png** — Repeated failed logins (up to 3) leading to account lockout, and the locked account rejecting further attempts (REQ-F-08, REQ-F-09).
- **sd4_change_password.png** — Authenticated member changing their password after verifying the current one (REQ-F-07).
- **sd5_admin_list_modify.png** — Admin listing all accounts and modifying a member's email/role (REQ-F-10, REQ-F-11).
- **sd6_admin_remove_user.png** — Admin removing a member account by email (REQ-F-12).

## Activity Diagrams (`activity_diagram/`)

- **AD_Register.png** — Step-by-step registration logic: input validation, email-uniqueness check, and account creation.
- **AD_login.png** — Login process combined with the account-lockout decision branch (3 failed attempts → lock).
- **AD_ChangePassword.png** — Password-change flow, including the wrong-current-password retry loop.
- **AD_ListUsers.png** — Admin listing all members, gated by an ADMIN role check.
- **AD_ModifyUser.png** — Admin modifying a member's details, including the role check and not-found path.
- **AD_RemoveUser.png** — Admin removing a member, including the role check and not-found path.

## State Diagram (`state_diagram/`)

**SMD_Member_v4.png** — Full lifecycle of a member account: `Unregistered → Registered → Authenticated` (session), with nested states for password change, failed login attempts, lockout, and removal. Also models the admin unlock mechanism that resets a locked account back to `Registered`.

---

*Diagrams built with draw.io, based on the User Stories and Product Backlog defined in `hands_on_1`/`hands_on_2`.*
