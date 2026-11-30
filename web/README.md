# SudokuVision Web

Versione web dell'app Android: stesso tema scuro, solver offline, generatore con soluzione e controllo, lezioni con quiz/XP/sblocco progressivo e OCR da fotocamera o galleria. Include inoltre una sezione **App** con download dell'APK e indicazioni per installarlo, suggerita come opzione migliore per un'esperienza illimitata.

## Deploy su Vercel

1. Vai su https://vercel.com/new e importa il repo `Scorpion-blaze08/SudokuVision`.
2. Imposta **Root Directory** = `web`.
3. Framework Preset: **Other** (site statico + una serverless function).
4. Build Command e Output Directory: lascia vuoti.
5. Aggiungi la variabile d'ambiente **GEMINI_API_KEY** (opzionale) con la tua chiave Gemini.
   - Se la variabile non è impostata, l'approfondimento AI usa automaticamente una spiegazione locale: il sito resta perfettamente funzionante.
   - La chiave resta solo lato server nella function `api/deep-dive.js`: non viene mai scritta nel JavaScript del browser.
6. Deploy.

## Test locale

```bash
cd web
python -m http.server 3000
```

Apri `http://localhost:3000`. Per testare la function AI localmente serve `vercel dev` con `GEMINI_API_KEY` impostata; senza chiave il fallback locale funziona comunque.

## Note

- L'APK Android è incluso come `web/SudokuVision.apk` e viene servito da `/SudokuVision.apk`.
- L'OCR usa Tesseract.js caricato da CDN al primo utilizzo: serve connessione internet e, per la fotocamera, contesto HTTPS (Vercel lo fornisce).
- Il solver, il generatore, le lezioni e il quiz girano tutti offline nel browser.
- Nessuna chiave API è presente nei file sorgente.
