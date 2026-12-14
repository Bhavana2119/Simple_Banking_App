# Simple Banking Application (Java, console)

Compile and run:

    mkdir -p out && javac -d out src/*.java
    java -cp out Main

Data is saved to `bank-data.txt` in the folder you run it from.
Passwords are stored as salted SHA-256 hashes (fine for learning, not for production).
