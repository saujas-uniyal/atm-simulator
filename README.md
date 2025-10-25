A simple ATM virtual simulator made in java.

Features:

	•	Implements user login (account number + PIN).
	•	Comes with a persistent “database” of users (file-based serialization). If no DB file exists it seeds a few example accounts.
	•	Supports deposit (credit), withdraw (debit), balance check, transaction history (recent transactions shown in GUI), and viewing statement.
	•	Lets users set their PIN when account is created and change/reset PIN:
	•	Change PIN when logged in (requires current PIN).
	•	Reset PIN from the login screen by answering a security question (seeded per-user).
	•	Frontend built with Java Swing (login screen → dashboard with buttons and panels).
	•	Uses BigDecimal for money and LocalDateTime for timestamps.
	•	Records transactions (with timestamp, type, amount, balance after transaction).


