# Datenschutzrichtlinie — InkMatrix

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD, 89 Queens Head Road, Birmingham, UK  
**Kontakt:** maanindersinghsidhu@gmail.com  
**Online-Richtlinie:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix

## 1. Offline-First & Keine Verfolgung
InkMatrix läuft standardmäßig zu 100% offline für Größenlauf-Kalkulationen, Sieb-/Stick-Kosten und Arbeitsbon-/CSV-Exporte. Wir zeigen **keine Werbung** und enthalten **keinerlei Werbe-SDKs oder Verhaltens-Tracker**.

## 2. Lokal gespeicherte Daten
Angebote, Rohwarenpreise, Pantone-Stationsvoreinstellungen und Stundensätze werden lokal auf Ihrem Gerät mithilfe von Android Room und DataStore Preferences gespeichert.

## 3. Optionaler Cloud-Sync & Google-Login
Wenn Sie sich in den Einstellungen optional mit Google anmelden, verwendet InkMatrix den Google Credential Manager und ein mandantenisoliertes Firebase Authentication-Konto (`ink-matrix-bkdes`) sowie eine dedizierte Cloud Firestore-Datenbank (`ink-matrix`) ausschließlich zur Sicherung und Synchronisierung Ihrer eigenen Angebote unter `/users/{uid}/`.

## 4. Design-Spezifikations-KI (Gemini 2.5 Flash)
Wenn Sie explizit ein Mockup-Bild zur KI-Schätzung auswählen, wird das ausgewählte Bild über Firebase AI Logic (`gemini-2.5-flash`) verarbeitet, um ausschließlich Farbseparierungen und Stichschätzungen zurückzugeben. Im Offline-Modus führt InkMatrix eine lokale heuristische Farbanalyse auf dem Gerät durch, ohne Netzwerkübertragung.

## 5. Käufe & Datenlöschung
In-App-Abonnements und lebenslange Freischaltungen werden über Google Play Billing abgewickelt. Um lokale Daten zu löschen, deinstallieren Sie die App oder löschen Sie gespeicherte Angebote im Katalog-Tab. Um die Löschung von Cloud-Daten zu beantragen, kontaktieren Sie `maanindersinghsidhu@gmail.com`.