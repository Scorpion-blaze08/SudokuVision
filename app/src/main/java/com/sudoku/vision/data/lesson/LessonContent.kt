package com.sudoku.vision.data.lesson

enum class LessonAccent { PRIMARY, SECONDARY, ACCENT, SUCCESS, WARNING }

sealed class LessonBlock {
    data class Section(
        val title: String,
        val body: String,
        val bullets: List<String>,
        val accent: LessonAccent
    ) : LessonBlock()

    data class Example(val title: String, val body: String) : LessonBlock()
    data class Tip(val title: String, val body: String) : LessonBlock()
}

data class QuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class LessonContent(
    val title: String,
    val kicker: String,
    val level: String,
    val durationMin: Int,
    val objective: String,
    val blocks: List<LessonBlock>,
    val questions: List<QuizQuestion>
)

object LessonCatalog {

    val lessons: List<LessonContent> = listOf(
        LessonContent(
            title = "Cos'è un Sudoku e le regole base",
            kicker = "FONDAMENTI",
            level = "Principiante",
            durationMin = 4,
            objective = "Riconoscere righe, colonne e blocchi 3x3 e applicare la regola del numero mancante.",
            blocks = listOf(
                LessonBlock.Section(
                    title = "La griglia",
                    body = "Un Sudoku classico è una griglia 9x9 divisa in 9 blocchi più piccoli da 3x3. Ogni casella appartiene sempre a tre unità: riga, colonna e blocco.",
                    bullets = listOf("9 righe orizzontali", "9 colonne verticali", "9 blocchi 3x3"),
                    accent = LessonAccent.PRIMARY
                ),
                LessonBlock.Section(
                    title = "La regola d'oro",
                    body = "In ogni riga, colonna e blocco i numeri da 1 a 9 devono comparire una sola volta. Non sono ammesse ripetizioni.",
                    bullets = listOf("Niente numeri doppi", "Ogni unità contiene tutti i numeri"),
                    accent = LessonAccent.SECONDARY
                ),
                LessonBlock.Example(
                    title = "ESEMPIO",
                    body = "Se una riga contiene 1, 2, 3, 4, 5, 6, 7, 8 manca il 9. Quel 9 deve andare nell'unica cella vuota della riga."
                ),
                LessonBlock.Tip(
                    title = "CONSIGLIO",
                    body = "Prima di scrivere un numero, controlla sempre riga, colonna e blocco. Se è già presente in anche una sola di queste unità, non puoi metterlo lì."
                )
            ),
            questions = listOf(
                QuizQuestion(
                    prompt = "Quanti numeri diversi deve contenere una riga completa?",
                    options = listOf("8", "9", "10"),
                    correctIndex = 1,
                    explanation = "Ogni riga contiene esattamente i numeri da 1 a 9, senza ripetizioni."
                ),
                QuizQuestion(
                    prompt = "In una riga ci sono già 1, 2, 3, 4, 5, 6, 7, 8. Quale numero manca?",
                    options = listOf("0", "9", "Nessuno"),
                    correctIndex = 1,
                    explanation = "Manca il 9: è l'unico numero della sequenza 1-9 non ancora presente."
                ),
                QuizQuestion(
                    prompt = "Un numero è già presente in una colonna. Puoi metterlo in un'altra cella della stessa colonna?",
                    options = listOf("Sì, se la riga è vuota", "No, mai", "Solo nel blocco centrale"),
                    correctIndex = 1,
                    explanation = "No. In una colonna non si possono ripetere numeri, indipendentemente dalla riga."
                )
            )
        ),
        LessonContent(
            title = "Naked Singles: cella con un solo candidato",
            kicker = "TECNICHE BASE",
            level = "Principiante",
            durationMin = 5,
            objective = "Trovare la cella con un solo candidato possibile e inserirla con sicurezza.",
            blocks = listOf(
                LessonBlock.Section(
                    title = "Cosa significa candidato",
                    body = "I candidati sono i numeri ancora possibili in una cella. Si ottengono eliminando quelli già presenti in riga, colonna e blocco.",
                    bullets = listOf("Rimuovi i numeri già usati", "Conta cosa resta"),
                    accent = LessonAccent.PRIMARY
                ),
                LessonBlock.Section(
                    title = "Naked Single",
                    body = "Se dopo le eliminazioni resta un solo candidato, quella cella ha un unico valore possibile. È una mossa certa: non serve indovinare.",
                    bullets = listOf("Un solo numero = mossa sicura", "Funziona in qualsiasi punto della griglia"),
                    accent = LessonAccent.SUCCESS
                ),
                LessonBlock.Example(
                    title = "ESEMPIO",
                    body = "Una cella ha come unico candidato il 4. Anche se non vedi subito il motivo, il 4 è obbligatorio: scrivilo e passa oltre."
                ),
                LessonBlock.Tip(
                    title = "CONSIGLIO",
                    body = "Segna i candidati in piccolo: quando una cella ne ha uno solo, diventa subito evidente."
                )
            ),
            questions = listOf(
                QuizQuestion(
                    prompt = "Cos'è un candidato?",
                    options = listOf("Un numero già scritto", "Un numero ancora possibile in una cella", "Un numero vietato"),
                    correctIndex = 1,
                    explanation = "Il candidato è un numero che potrebbe andare in quella cella dopo aver eliminato i conflitti."
                ),
                QuizQuestion(
                    prompt = "Se in una cella resta un solo candidato, cosa devi fare?",
                    options = listOf("Inserirlo", "Cancellarlo", "Passare a un'altra cella"),
                    correctIndex = 0,
                    explanation = "Quel numero è obbligatorio: inserirlo è sempre una mossa sicura."
                ),
                QuizQuestion(
                    prompt = "Quale tecnica usa solo l'eliminazione dei numeri già presenti in riga, colonna e blocco?",
                    options = listOf("X-Wing", "Naked Single", "Swordfish"),
                    correctIndex = 1,
                    explanation = "Il Naked Single nasce proprio quando, dopo le eliminazioni, resta un solo candidato."
                )
            )
        ),
        LessonContent(
            title = "Hidden Singles: numero in una sola cella",
            kicker = "TECNICHE BASE",
            level = "Intermedio",
            durationMin = 5,
            objective = "Individuare un numero che può stare in una sola cella di un'unità, anche se quella cella ha altri candidati.",
            blocks = listOf(
                LessonBlock.Section(
                    title = "Guarda il numero, non la cella",
                    body = "A volte una cella ha più candidati, ma un certo numero può comparire in una sola posizione della riga, colonna o blocco. Quel numero è nascosto ma obbligatorio.",
                    bullets = listOf("Controlla dove può andare quel numero", "Se è unico, è certo"),
                    accent = LessonAccent.SECONDARY
                ),
                LessonBlock.Section(
                    title = "Perché funziona",
                    body = "Ogni unità deve contenere quel numero. Se esiste un solo posto possibile, deve andare proprio lì. È diverso dal Naked Single: la cella può avere anche altri candidati.",
                    bullets = listOf("Diverso dal Naked Single", "La cella può avere più candidati"),
                    accent = LessonAccent.PRIMARY
                ),
                LessonBlock.Example(
                    title = "ESEMPIO",
                    body = "Nella riga 3 il numero 7 può andare solo in colonna 5. Anche se quella cella ha candidati {2, 7}, il 7 è l'unica possibilità per la riga."
                ),
                LessonBlock.Tip(
                    title = "CONSIGLIO",
                    body = "Quando ti blocchi, scegli un numero (per esempio il 5) e cerca in quali celle della riga può entrare."
                )
            ),
            questions = listOf(
                QuizQuestion(
                    prompt = "Nel Hidden Single, cosa cerchi?",
                    options = listOf("La cella con un solo candidato", "Il numero che ha una sola posizione possibile", "Il numero mancante in tutta la griglia"),
                    correctIndex = 1,
                    explanation = "Cerchi un numero che, in una data riga, colonna o blocco, può stare in un'unica cella."
                ),
                QuizQuestion(
                    prompt = "Una cella ha candidati {2, 7} ma il 7 può stare solo lì nella riga. Cosa puoi concludere?",
                    options = listOf("Il 2 è certo", "Il 7 è certo", "Non si può concludere nulla"),
                    correctIndex = 1,
                    explanation = "Il 7 deve occupare quella cella: è l'unico posto disponibile per il 7 nella riga."
                ),
                QuizQuestion(
                    prompt = "Qual è la differenza principale tra Naked e Hidden Single?",
                    options = listOf("Naked guarda la cella, Hidden guarda il numero", "Naked è sempre più difficile", "Hidden riguarda solo i blocchi"),
                    correctIndex = 0,
                    explanation = "Nel Naked Single guardi i candidati della cella; nel Hidden Single segui un numero e trovi l'unica cella possibile."
                )
            )
        ),
        LessonContent(
            title = "Eliminazione per riga, colonna e blocco",
            kicker = "TECNICHE BASE",
            level = "Intermedio",
            durationMin = 6,
            objective = "Usare righe, colonne e blocchi per rimuovere candidati e sbloccare nuove mosse.",
            blocks = listOf(
                LessonBlock.Section(
                    title = "Tre unità, tre filtri",
                    body = "Ogni cella appartiene a una riga, una colonna e un blocco 3x3. Un numero presente in anche una sola di queste unità non è più un candidato valido per quella cella.",
                    bullets = listOf("Riga", "Colonna", "Blocco"),
                    accent = LessonAccent.PRIMARY
                ),
                LessonBlock.Section(
                    title = "Effetto a catena",
                    body = "Ogni eliminazione può trasformare un Hidden Single in un Naked Single. Rimuovere un candidato è già un progresso, anche se non scrivi subito il numero.",
                    bullets = listOf("Rimuovi", "Ricontrolla", "Inserisci"),
                    accent = LessonAccent.SUCCESS
                ),
                LessonBlock.Example(
                    title = "ESEMPIO",
                    body = "Se il 6 è già in riga 2, elimina il 6 da tutte le celle vuote della riga 2. Se una cella resta con il solo candidato 6, hai trovato la mossa."
                ),
                LessonBlock.Tip(
                    title = "CONSIGLIO",
                    body = "Lavora con calma e aggiorna i candidati dopo ogni inserimento: le mosse successive nascono proprio da lì."
                )
            ),
            questions = listOf(
                QuizQuestion(
                    prompt = "Un numero è già presente nella riga di una cella vuota. Puoi ancora considerarlo candidato per quella cella?",
                    options = listOf("Sì", "No", "Solo se è nel blocco"),
                    correctIndex = 1,
                    explanation = "No: la riga contiene già quel numero, quindi non può comparire di nuovo."
                ),
                QuizQuestion(
                    prompt = "Quali unità devi controllare per eliminare i candidati di una cella?",
                    options = listOf("Riga e colonna", "Riga, colonna e blocco", "Solo il blocco"),
                    correctIndex = 1,
                    explanation = "La cella appartiene a tre unità: tutte e tre possono eliminare candidati."
                ),
                QuizQuestion(
                    prompt = "Cosa può succedere dopo un'eliminazione?",
                    options = listOf("La griglia si risolve da sola", "Un altro candidato diventa unico", "Non cambia nulla"),
                    correctIndex = 1,
                    explanation = "Eliminando un candidato puoi creare un Naked Single o un Hidden Single."
                )
            )
        ),
        LessonContent(
            title = "Strategie avanzate: coppie e terne nude",
            kicker = "STRATEGIE AVANZATE",
            level = "Avanzato",
            durationMin = 7,
            objective = "Applicare naked pairs e naked triples per eliminare candidati da altre celle della stessa unità.",
            blocks = listOf(
                LessonBlock.Section(
                    title = "Naked pair",
                    body = "Due celle della stessa unità hanno esattamente gli stessi due candidati, per esempio {3, 8}. Quei due numeri devono occupare quelle celle: rimuovili da tutte le altre celle dell'unità.",
                    bullets = listOf("Due celle", "Due numeri", "Eliminazione nelle altre celle"),
                    accent = LessonAccent.PRIMARY
                ),
                LessonBlock.Section(
                    title = "Naked triple",
                    body = "Tre celle hanno candidati contenuti in tre numeri, per esempio {1, 4}, {1, 4, 7}, {4, 7}. Quei tre numeri restano nelle tre celle, quindi puoi eliminarli altrove.",
                    bullets = listOf("Tre celle", "Tre numeri", "Stessa unità"),
                    accent = LessonAccent.SECONDARY
                ),
                LessonBlock.Example(
                    title = "ESEMPIO",
                    body = "In un blocco due celle sono {2, 9}. Rimuovi 2 e 9 da tutte le altre celle del blocco, anche se sembrano candidati possibili."
                ),
                LessonBlock.Tip(
                    title = "CONSIGLIO",
                    body = "La regola vale solo se i candidati sono esattamente quei due o tre numeri. Se una cella ha un quarto numero, non è una coppia."
                )
            ),
            questions = listOf(
                QuizQuestion(
                    prompt = "In una naked pair, due celle hanno candidati {3, 8}. Cosa fai con 3 e 8 nelle altre celle della stessa unità?",
                    options = listOf("Li lasci", "Li rimuovi", "Li trasformi in 9"),
                    correctIndex = 1,
                    explanation = "I due numeri sono già riservati a quelle due celle: vanno eliminati dalle altre."
                ),
                QuizQuestion(
                    prompt = "Una naked triple coinvolge...",
                    options = listOf("Due celle e due numeri", "Tre celle e tre numeri", "Quattro celle e due numeri"),
                    correctIndex = 1,
                    explanation = "Tre celle i cui candidati sono contenuti in tre numeri formano una naked triple."
                ),
                QuizQuestion(
                    prompt = "Una naked pair è valida se...",
                    options = listOf("Le due celle hanno esattamente gli stessi due candidati", "Le due celle sono vicine", "Uno dei numeri è già scritto"),
                    correctIndex = 0,
                    explanation = "Conta solo l'insieme dei candidati: devono essere gli stessi due numeri, non la posizione."
                )
            )
        ),
        LessonContent(
            title = "X-Wing e Swordfish (avanzato)",
            kicker = "STRATEGIE AVANZATE",
            level = "Esperto",
            durationMin = 8,
            objective = "Riconoscere pattern avanzati su righe e colonne per eliminare più candidati in una volta.",
            blocks = listOf(
                LessonBlock.Section(
                    title = "X-Wing",
                    body = "Quando un numero ha esattamente due posizioni possibili in due righe e queste cadono nelle stesse due colonne, si forma un rettangolo. Puoi eliminare quel numero dalle altre celle di quelle colonne.",
                    bullets = listOf("2 righe", "2 colonne", "Rettangolo"),
                    accent = LessonAccent.PRIMARY
                ),
                LessonBlock.Section(
                    title = "Swordfish",
                    body = "È la versione estesa dell'X-Wing: tre righe e tre colonne. Se il numero appare solo in quelle posizioni, puoi eliminarlo dalle altre celle delle colonne coinvolte.",
                    bullets = listOf("3 righe", "3 colonne", "Più avanzato"),
                    accent = LessonAccent.SECONDARY
                ),
                LessonBlock.Example(
                    title = "ESEMPIO",
                    body = "Il 5 può stare solo in colonna 2 o colonna 7 in due righe diverse. Le altre celle delle colonne 2 e 7 non possono contenere 5."
                ),
                LessonBlock.Tip(
                    title = "CONSIGLIO",
                    body = "Controlla prima le righe, poi le colonne. Se non trovi il rettangolo, torna alle tecniche più semplici: ogni mossa conta."
                )
            ),
            questions = listOf(
                QuizQuestion(
                    prompt = "L'X-Wing coinvolge...",
                    options = listOf("2 righe e 2 colonne", "3 righe e 3 colonne", "1 riga e 2 colonne"),
                    correctIndex = 0,
                    explanation = "L'X-Wing si costruisce su due righe e due colonne, formando un rettangolo."
                ),
                QuizQuestion(
                    prompt = "Nello Swordfish, se un numero appare solo in tre righe e tre colonne, puoi...",
                    options = listOf("Eliminarlo dalle altre celle di quelle colonne", "Scriverlo in tutte le celle", "Ignorarlo"),
                    correctIndex = 0,
                    explanation = "Il pattern garantisce che il numero occupi quelle colonne, quindi puoi eliminarlo altrove."
                ),
                QuizQuestion(
                    prompt = "Quando conviene usare queste tecniche?",
                    options = listOf("Subito, sempre", "Dopo aver provato singles ed eliminazioni", "Solo nell'ultima cella"),
                    correctIndex = 1,
                    explanation = "Sono strumenti avanzati: prima sfrutta le tecniche semplici e le eliminazioni."
                )
            )
        )
    )
}
