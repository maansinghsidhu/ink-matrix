# Informativa sulla Privacy — InkMatrix

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD, 89 Queens Head Road, Birmingham, UK  
**Contatto:** maanindersinghsidhu@gmail.com  
**Informativa online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix

## 1. Funzionamento Offline-First e Zero Tracciamento
InkMatrix funziona al 100% offline per impostazione predefinita per il calcolo dei preventivi di abbigliamento, i costi di serigrafia/ricamo e le esportazioni di schede lavoro o CSV. Mostriamo **zero pubblicità** e includiamo **zero SDK pubblicitari o traccianti comportamentali**.

## 2. Dati Memorizzati Localmente
I preventivi, i costi dei capi base, i preset delle stazioni Pantone e le preferenze sulle tariffe orarie del laboratorio sono memorizzati localmente sul dispositivo utilizzando Android Room e DataStore Preferences.

## 3. Sincronizzazione Cloud e Accesso Google Opzionali
Se scegli di accedere con Google nelle Impostazioni, InkMatrix utilizza Google Credential Manager, un tenant Firebase Authentication isolato (`ink-matrix-bkdes`) e un database Cloud Firestore dedicato (`ink-matrix`) esclusivamente per eseguire il backup e sincronizzare i tuoi preventivi sotto `/users/{uid}/`.

## 4. IA per Specifiche Grafiche (Gemini 2.5 Flash)
Quando scegli esplicitamente un'immagine di bozzetto per la stima IA, l'immagine selezionata viene elaborata tramite Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per restituire stime di separazione colori e punti. Quando sei offline, InkMatrix esegue un'analisi euristica locale dei colori senza trasmissione di rete.

## 5. Acquisti ed Eliminazione Dati
Gli abbonamenti in-app e gli sblocchi a vita sono gestiti da Google Play Billing. Per eliminare i dati locali, disinstalla l'app o elimina i preventivi salvati nella scheda Catalogo. Per richiedere l'eliminazione dei dati cloud, contatta `maanindersinghsidhu@gmail.com`.
