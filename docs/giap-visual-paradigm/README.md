# Giáp — Activity & Sequence diagrams

PlantUML sources for the Giáp scope shown in the task sheets: registration, login/logout, OTP, password recovery, personal profile, password change, and user administration (create/update/delete/lock/unlock).

Import/render each `.puml` file independently in Visual Paradigm.

## Assumptions to compare with the team's existing model

- User administration requires an authenticated Admin. A player may edit their own profile and password.
- Registration and password recovery send OTP to a verified email or phone. OTP expiry and retry limits are configurable.
- Passwords are stored as hashes. Password reset and lock revoke active sessions; logout revokes the current session.
- A locked account cannot sign in. Admin deletion is soft deletion so game history remains valid.
- Recovery responses do not reveal whether an email/phone exists.

The screenshots identify features but do not specify their detailed security rules or API contracts.
