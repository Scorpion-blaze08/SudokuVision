# AI Sudoku Vision & Tutor (Android)

App Android che implementa il progetto "AI Sudoku Vision & Tutor" della traccia:
scatta una foto a un Sudoku cartaceo, digitalizza lo schema con Google Gemini,
permette la correzione manuale e offre suggerimenti mosse / risoluzione completa.

## Funzionalità

- **Sezione API Key**: incolla la tua Gemini API Key (salvata in SharedPreferences).
- **Acquisizione immagine**: scatto foto con fotocamera o selezione dalla galleria.
- **OCR Sudoku**: invio immagine a Gemini (gemini-3-flash-preview) con Structured Output JSON.
- **Griglia editabile**: rendering 9x9, correzione manuale degli errori di riconoscimento.
- **Suggerisci Mossa**: solutore locale (offline) trova la mossa più semplice e spiega la logica.
- **Risolvi Sudoku**: solutore locale (backtracking) + evidenziazione celle AI.

## Bonus implementati

- Solutore offline: backtracking locale (100% esatto) + suggerimenti con spiegazione generata localmente.

## Setup

1. Apri il progetto in Android Studio.
2. Sync Gradle.
3. Avvia l'app su emulatore o dispositivo.
4. Nella schermata principale, incolla la tua Gemini API Key e premi "Salva API Key".
5. Scatta una foto o scegli dalla galleria.
6. Premi "Analizza Sudoku (OCR)".
7. Correggi eventuali errori nella griglia.
8. Usa "Suggerisci Mossa" o "Risolvi Sudoku".

## Ottenere una Gemini API Key

Vai su [Google AI Studio](https://aistudio.google.com) e crea una API Key gratuita.

## Struttura del progetto

```
app/src/main/java/com/sudoku/vision/
├── MainActivity.kt
├── data/
│   ├── api/GeminiApi.kt, GeminiRepository.kt
│   └── model/SudokuGrid.kt
├── ui/
│   ├── components/SudokuGridView.kt
│   ├── viewmodel/SudokuViewModel.kt
│   └── theme/
└── util/
    ├── SudokuSolver.kt
    └── ImageUtils.kt
```

## Note

- La API Key è salvata localmente sul dispositivo (SharedPreferences), non nel codice.
- Non caricare mai la API Key su repository pubblici.
