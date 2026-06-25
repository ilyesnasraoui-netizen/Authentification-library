# Hands-on #5 – Login Service

I added a new endpoint `/login` in `AuthController.java`.
It takes a username and password, checks if the username
exists in memory and if the password matches.
If it matches, it returns "OK". If not, it returns "NOT OK".
I also added a check for null values to avoid a server error when the username does not exist.
