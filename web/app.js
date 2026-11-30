const STORAGE_KEY = 'sudokuvision_web_v1';
const app = document.getElementById('app');
const modalRoot = document.getElementById('modalRoot');
const popupRoot = document.getElementById('popupRoot');

const ACCENT = {
  PRIMARY: 'var(--primary)',
  SECONDARY: 'var(--secondary)',
  ACCENT: 'var(--accent)',
  SUCCESS: 'var(--success)',
  WARNING: 'var(--warning)'
};

const LESSONS = [
  {
    title: "Cos'è un Sudoku e le regole base",
    kicker: 'FONDAMENTI',
    level: 'Principiante',
    duration: 4,
    objective: 'Riconoscere righe, colonne e blocchi 3x3 e applicare la regola del numero mancante.',
    blocks: [
      { type: 'section', title: 'La griglia', body: 'Un Sudoku classico è una griglia 9x9 divisa in 9 blocchi più piccoli da 3x3. Ogni casella appartiene sempre a tre unità: riga, colonna e blocco.', bullets: ['9 righe orizzontali', '9 colonne verticali', '9 blocchi 3x3'], accent: 'PRIMARY' },
      { type: 'section', title: 'La regola d’oro', body: 'In ogni riga, colonna e blocco i numeri da 1 a 9 devono comparire una sola volta. Non sono ammesse ripetizioni.', bullets: ['Niente numeri doppi', 'Ogni unità contiene tutti i numeri'], accent: 'SECONDARY' },
      { type: 'example', title: 'ESEMPIO', body: 'Se una riga contiene 1, 2, 3, 4, 5, 6, 7, 8 manca il 9. Quel 9 deve andare nell’unica cella vuota della riga.' },
      { type: 'tip', title: 'CONSIGLIO', body: 'Prima di scrivere un numero, controlla sempre riga, colonna e blocco. Se è già presente in anche una sola di queste unità, non puoi metterlo lì.' }
    ],
    questions: [
      { prompt: 'Quanti numeri diversi deve contenere una riga completa?', options: ['8', '9', '10'], correct: 1, explanation: 'Ogni riga contiene esattamente i numeri da 1 a 9, senza ripetizioni.' },
      { prompt: 'In una riga ci sono già 1, 2, 3, 4, 5, 6, 7, 8. Quale numero manca?', options: ['0', '9', 'Nessuno'], correct: 1, explanation: 'Manca il 9: è l’unico numero della sequenza 1-9 non ancora presente.' },
      { prompt: 'Un numero è già presente in una colonna. Puoi metterlo in un’altra cella della stessa colonna?', options: ['Sì, se la riga è vuota', 'No, mai', 'Solo nel blocco centrale'], correct: 1, explanation: 'No. In una colonna non si possono ripetere numeri, indipendentemente dalla riga.' }
    ]
  },
  {
    title: 'Naked Singles: cella con un solo candidato',
    kicker: 'TECNICHE BASE',
    level: 'Principiante',
    duration: 5,
    objective: 'Trovare la cella con un solo candidato possibile e inserirla con sicurezza.',
    blocks: [
      { type: 'section', title: 'Cosa significa candidato', body: 'I candidati sono i numeri ancora possibili in una cella. Si ottengono eliminando quelli già presenti in riga, colonna e blocco.', bullets: ['Rimuovi i numeri già usati', 'Conta cosa resta'], accent: 'PRIMARY' },
      { type: 'section', title: 'Naked Single', body: 'Se dopo le eliminazioni resta un solo candidato, quella cella ha un unico valore possibile. È una mossa certa: non serve indovinare.', bullets: ['Un solo numero = mossa sicura', 'Funziona in qualsiasi punto della griglia'], accent: 'SUCCESS' },
      { type: 'example', title: 'ESEMPIO', body: 'Una cella ha come unico candidato il 4. Anche se non vedi subito il motivo, il 4 è obbligatorio: scrivilo e passa oltre.' },
      { type: 'tip', title: 'CONSIGLIO', body: 'Segna i candidati in piccolo: quando una cella ne ha uno solo, diventa subito evidente.' }
    ],
    questions: [
      { prompt: 'Cos’è un candidato?', options: ['Un numero già scritto', 'Un numero ancora possibile in una cella', 'Un numero vietato'], correct: 1, explanation: 'Il candidato è un numero che potrebbe andare in quella cella dopo aver eliminato i conflitti.' },
      { prompt: 'Se in una cella resta un solo candidato, cosa devi fare?', options: ['Inserirlo', 'Cancellarlo', 'Passare a un’altra cella'], correct: 0, explanation: 'Quel numero è obbligatorio: inserirlo è sempre una mossa sicura.' },
      { prompt: 'Quale tecnica usa solo l’eliminazione dei numeri già presenti in riga, colonna e blocco?', options: ['X-Wing', 'Naked Single', 'Swordfish'], correct: 1, explanation: 'Il Naked Single nasce proprio quando, dopo le eliminazioni, resta un solo candidato.' }
    ]
  },
  {
    title: 'Hidden Singles: numero in una sola cella',
    kicker: 'TECNICHE BASE',
    level: 'Intermedio',
    duration: 5,
    objective: 'Individuare un numero che può stare in una sola cella di un’unità, anche se quella cella ha altri candidati.',
    blocks: [
      { type: 'section', title: 'Guarda il numero, non la cella', body: 'A volte una cella ha più candidati, ma un certo numero può comparire in una sola posizione della riga, colonna o blocco. Quel numero è nascosto ma obbligatorio.', bullets: ['Controlla dove può andare quel numero', 'Se è unico, è certo'], accent: 'SECONDARY' },
      { type: 'section', title: 'Perché funziona', body: 'Ogni unità deve contenere quel numero. Se esiste un solo posto possibile, deve andare proprio lì. È diverso dal Naked Single: la cella può avere anche altri candidati.', bullets: ['Diverso dal Naked Single', 'La cella può avere più candidati'], accent: 'PRIMARY' },
      { type: 'example', title: 'ESEMPIO', body: 'Nella riga 3 il numero 7 può andare solo in colonna 5. Anche se quella cella ha candidati {2, 7}, il 7 è l’unica possibilità per la riga.' },
      { type: 'tip', title: 'CONSIGLIO', body: 'Quando ti blocchi, scegli un numero (per esempio il 5) e cerca in quali celle della riga può entrare.' }
    ],
    questions: [
      { prompt: 'Nel Hidden Single, cosa cerchi?', options: ['La cella con un solo candidato', 'Il numero che ha una sola posizione possibile', 'Il numero mancante in tutta la griglia'], correct: 1, explanation: 'Cerchi un numero che, in una data riga, colonna o blocco, può stare in un’unica cella.' },
      { prompt: 'Una cella ha candidati {2, 7} ma il 7 può stare solo lì nella riga. Cosa puoi concludere?', options: ['Il 2 è certo', 'Il 7 è certo', 'Non si può concludere nulla'], correct: 1, explanation: 'Il 7 deve occupare quella cella: è l’unico posto disponibile per il 7 nella riga.' },
      { prompt: 'Qual è la differenza principale tra Naked e Hidden Single?', options: ['Naked guarda la cella, Hidden guarda il numero', 'Naked è sempre più difficile', 'Hidden riguarda solo i blocchi'], correct: 0, explanation: 'Nel Naked Single guardi i candidati della cella; nel Hidden Single segui un numero e trovi l’unica cella possibile.' }
    ]
  },
  {
    title: 'Eliminazione per riga, colonna e blocco',
    kicker: 'TECNICHE BASE',
    level: 'Intermedio',
    duration: 6,
    objective: 'Usare righe, colonne e blocchi per rimuovere candidati e sbloccare nuove mosse.',
    blocks: [
      { type: 'section', title: 'Tre unità, tre filtri', body: 'Ogni cella appartiene a una riga, una colonna e un blocco 3x3. Un numero presente in anche una sola di queste unità non è più un candidato valido per quella cella.', bullets: ['Riga', 'Colonna', 'Blocco'], accent: 'PRIMARY' },
      { type: 'section', title: 'Effetto a catena', body: 'Ogni eliminazione può trasformare un Hidden Single in un Naked Single. Rimuovere un candidato è già un progresso, anche se non scrivi subito il numero.', bullets: ['Rimuovi', 'Ricontrolla', 'Inserisci'], accent: 'SUCCESS' },
      { type: 'example', title: 'ESEMPIO', body: 'Se il 6 è già in riga 2, elimina il 6 da tutte le celle vuote della riga 2. Se una cella resta con il solo candidato 6, hai trovato la mossa.' },
      { type: 'tip', title: 'CONSIGLIO', body: 'Lavora con calma e aggiorna i candidati dopo ogni inserimento: le mosse successive nascono proprio da lì.' }
    ],
    questions: [
      { prompt: 'Un numero è già presente nella riga di una cella vuota. Puoi ancora considerarlo candidato per quella cella?', options: ['Sì', 'No', 'Solo se è nel blocco'], correct: 1, explanation: 'No: la riga contiene già quel numero, quindi non può comparire di nuovo.' },
      { prompt: 'Quali unità devi controllare per eliminare i candidati di una cella?', options: ['Riga e colonna', 'Riga, colonna e blocco', 'Solo il blocco'], correct: 1, explanation: 'La cella appartiene a tre unità: tutte e tre possono eliminare candidati.' },
      { prompt: 'Cosa può succedere dopo un’eliminazione?', options: ['La griglia si risolve da sola', 'Un altro candidato diventa unico', 'Non cambia nulla'], correct: 1, explanation: 'Eliminando un candidato puoi creare un Naked Single o un Hidden Single.' }
    ]
  },
  {
    title: 'Strategie avanzate: coppie e terne nude',
    kicker: 'STRATEGIE AVANZATE',
    level: 'Avanzato',
    duration: 7,
    objective: 'Applicare naked pairs e naked triples per eliminare candidati da altre celle della stessa unità.',
    blocks: [
      { type: 'section', title: 'Naked pair', body: 'Due celle della stessa unità hanno esattamente gli stessi due candidati, per esempio {3, 8}. Quei due numeri devono occupare quelle celle: rimuovili da tutte le altre celle dell’unità.', bullets: ['Due celle', 'Due numeri', 'Eliminazione nelle altre celle'], accent: 'PRIMARY' },
      { type: 'section', title: 'Naked triple', body: 'Tre celle hanno candidati contenuti in tre numeri, per esempio {1, 4}, {1, 4, 7}, {4, 7}. Quei tre numeri restano nelle tre celle, quindi puoi eliminarli altrove.', bullets: ['Tre celle', 'Tre numeri', 'Stessa unità'], accent: 'SECONDARY' },
      { type: 'example', title: 'ESEMPIO', body: 'In un blocco due celle sono {2, 9}. Rimuovi 2 e 9 da tutte le altre celle del blocco, anche se sembrano candidati possibili.' },
      { type: 'tip', title: 'CONSIGLIO', body: 'La regola vale solo se i candidati sono esattamente quei due o tre numeri. Se una cella ha un quarto numero, non è una coppia.' }
    ],
    questions: [
      { prompt: 'In una naked pair, due celle hanno candidati {3, 8}. Cosa fai con 3 e 8 nelle altre celle della stessa unità?', options: ['Li lasci', 'Li rimuovi', 'Li trasformi in 9'], correct: 1, explanation: 'I due numeri sono già riservati a quelle due celle: vanno eliminati dalle altre.' },
      { prompt: 'Una naked triple coinvolge…', options: ['Due celle e due numeri', 'Tre celle e tre numeri', 'Quattro celle e due numeri'], correct: 1, explanation: 'Tre celle i cui candidati sono contenuti in tre numeri formano una naked triple.' },
      { prompt: 'Una naked pair è valida se…', options: ['Le due celle hanno esattamente gli stessi due candidati', 'Le due celle sono vicine', 'Uno dei numeri è già scritto'], correct: 0, explanation: 'Conta solo l’insieme dei candidati: devono essere gli stessi due numeri, non la posizione.' }
    ]
  },
  {
    title: 'X-Wing e Swordfish (avanzato)',
    kicker: 'STRATEGIE AVANZATE',
    level: 'Esperto',
    duration: 8,
    objective: 'Riconoscere pattern avanzati su righe e colonne per eliminare più candidati in una volta.',
    blocks: [
      { type: 'section', title: 'X-Wing', body: 'Quando un numero ha esattamente due posizioni possibili in due righe e queste cadono nelle stesse due colonne, si forma un rettangolo. Puoi eliminare quel numero dalle altre celle di quelle colonne.', bullets: ['2 righe', '2 colonne', 'Rettangolo'], accent: 'PRIMARY' },
      { type: 'section', title: 'Swordfish', body: 'È la versione estesa dell’X-Wing: tre righe e tre colonne. Se il numero appare solo in quelle posizioni, puoi eliminarlo dalle altre celle delle colonne coinvolte.', bullets: ['3 righe', '3 colonne', 'Più avanzato'], accent: 'SECONDARY' },
      { type: 'example', title: 'ESEMPIO', body: 'Il 5 può stare solo in colonna 2 o colonna 7 in due righe diverse. Le altre celle delle colonne 2 e 7 non possono contenere 5.' },
      { type: 'tip', title: 'CONSIGLIO', body: 'Controlla prima le righe, poi le colonne. Se non trovi il rettangolo, torna alle tecniche più semplici: ogni mossa conta.' }
    ],
    questions: [
      { prompt: 'L’X-Wing coinvolge…', options: ['2 righe e 2 colonne', '3 righe e 3 colonne', '1 riga e 2 colonne'], correct: 0, explanation: 'L’X-Wing si costruisce su due righe e due colonne, formando un rettangolo.' },
      { prompt: 'Nello Swordfish, se un numero appare solo in tre righe e tre colonne, puoi…', options: ['Eliminarlo dalle altre celle di quelle colonne', 'Scriverlo in tutte le celle', 'Ignorarlo'], correct: 0, explanation: 'Il pattern garantisce che il numero occupi quelle colonne, quindi puoi eliminarlo altrove.' },
      { prompt: 'Quando conviene usare queste tecniche?', options: ['Subito, sempre', 'Dopo aver provato singles ed eliminazioni', 'Solo nell’ultima cella'], correct: 1, explanation: 'Sono strumenti avanzati: prima sfrutta le tecniche semplici e le eliminazioni.' }
    ]
  }
];

function loadState() {
  try {
    const raw = JSON.parse(localStorage.getItem(STORAGE_KEY) || '{}');
    return {
      xp: Number(raw.xp) || 0,
      completed: Array.isArray(raw.completed) ? raw.completed : [],
      scores: raw.scores && typeof raw.scores === 'object' ? raw.scores : {}
    };
  } catch (_) {
    return { xp: 0, completed: [], scores: {} };
  }
}

let saved = loadState();
let section = 'sudoku';
let sudokuGrid = emptyGrid();
let sudokuSolution = null;
let sudokuMessage = 'Inserisci un Sudoku o scatta una foto per iniziare.';
let sudokuSelected = null;
let sudokuHighlight = null;
let capturedImage = null;
let cameraStream = null;
let tesseractPromise = null;
let lessonState = null;
let generatorPuzzle = emptyGrid();
let generatorSolution = emptyGrid();
let generatorCurrent = emptyGrid();
let generatorDifficulty = 1;
let generatorViewSolution = false;
let generatorStatus = '';

function saveState() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(saved));
}

function esc(value) {
  return String(value).replace(/[&<>"']/g, ch => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[ch]));
}

function emptyGrid() { return Array.from({ length: 9 }, () => Array(9).fill(0)); }
function cloneGrid(g) { return g.map(row => row.slice()); }
function isFull(g) { return g.every(row => row.every(v => v !== 0)); }
function gridsEqual(a, b) { return a.every((row, r) => row.every((v, c) => v === b[r][c])); }

function isGridValid(g) {
  const groups = [];
  for (let i = 0; i < 9; i++) groups.push(g[i].slice());
  for (let c = 0; c < 9; c++) groups.push(g.map(row => row[c]));
  for (let br = 0; br < 9; br += 3) {
    for (let bc = 0; bc < 9; bc += 3) {
      const box = [];
      for (let r = br; r < br + 3; r++) for (let c = bc; c < bc + 3; c++) box.push(g[r][c]);
      groups.push(box);
    }
  }
  return groups.every(group => {
    const values = group.filter(v => v !== 0);
    return new Set(values).size === values.length;
  });
}

function candidates(g, r, c) {
  if (g[r][c] !== 0) return [];
  const used = new Set();
  for (let i = 0; i < 9; i++) { used.add(g[r][i]); used.add(g[i][c]); }
  const br = Math.floor(r / 3) * 3;
  const bc = Math.floor(c / 3) * 3;
  for (let i = br; i < br + 3; i++) for (let j = bc; j < bc + 3; j++) used.add(g[i][j]);
  return [1, 2, 3, 4, 5, 6, 7, 8, 9].filter(v => !used.has(v));
}

function solveGrid(grid) {
  const g = cloneGrid(grid);
  function rec() {
    let best = null;
    let bestCands = null;
    for (let r = 0; r < 9; r++) {
      for (let c = 0; c < 9; c++) {
        if (g[r][c] !== 0) continue;
        const cand = candidates(g, r, c);
        if (cand.length === 0) return false;
        if (!best || cand.length < bestCands.length) {
          best = [r, c];
          bestCands = cand;
          if (cand.length === 1) break;
        }
      }
      if (best && bestCands.length === 1) break;
    }
    if (!best) return true;
    const [r, c] = best;
    for (const v of bestCands) {
      g[r][c] = v;
      if (rec()) return true;
      g[r][c] = 0;
    }
    return false;
  }
  return rec() ? g : null;
}

function shuffle(arr) {
  const a = arr.slice();
  for (let i = a.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [a[i], a[j]] = [a[j], a[i]];
  }
  return a;
}

function generateFull() {
  const g = emptyGrid();
  function fill(pos) {
    if (pos === 81) return true;
    const r = Math.floor(pos / 9);
    const c = pos % 9;
    for (const v of shuffle([1, 2, 3, 4, 5, 6, 7, 8, 9])) {
      if (candidates(g, r, c).includes(v)) {
        g[r][c] = v;
        if (fill(pos + 1)) return true;
        g[r][c] = 0;
      }
    }
    return false;
  }
  fill(0);
  return g;
}

function countSolutions(grid) {
  const g = cloneGrid(grid);
  let count = 0;
  function rec() {
    if (count >= 2) return;
    let best = null;
    let bestCands = null;
    for (let r = 0; r < 9; r++) {
      for (let c = 0; c < 9; c++) {
        if (g[r][c] !== 0) continue;
        const cand = candidates(g, r, c);
        if (cand.length === 0) return;
        if (!best || cand.length < bestCands.length) { best = [r, c]; bestCands = cand; }
      }
    }
    if (!best) { count++; return; }
    const [r, c] = best;
    for (const v of bestCands) {
      g[r][c] = v;
      rec();
      g[r][c] = 0;
      if (count >= 2) return;
    }
  }
  rec();
  return count;
}

function generatePuzzle(removeCount) {
  const full = generateFull();
  const puzzle = cloneGrid(full);
  let removed = 0;
  for (const idx of shuffle([...Array(81).keys()])) {
    if (removed >= removeCount) break;
    const r = Math.floor(idx / 9);
    const c = idx % 9;
    const backup = puzzle[r][c];
    puzzle[r][c] = 0;
    if (countSolutions(puzzle) !== 1) puzzle[r][c] = backup;
    else removed++;
  }
  return { puzzle, solution: full };
}

function findHint(g) {
  for (let r = 0; r < 9; r++) {
    for (let c = 0; c < 9; c++) {
      const cand = candidates(g, r, c);
      if (cand.length === 1) {
        return { r, c, v: cand[0], text: `Naked Single: in R${r + 1} C${c + 1} l’unico candidato è ${cand[0]}.` };
      }
    }
  }
  for (let unit = 0; unit < 9; unit++) {
    for (const v of [1, 2, 3, 4, 5, 6, 7, 8, 9]) {
      const spots = [];
      for (let i = 0; i < 9; i++) if (candidates(g, unit, i).includes(v)) spots.push([unit, i]);
      if (spots.length === 1 && g[spots[0][0]][spots[0][1]] === 0) {
        const [r, c] = spots[0];
        return { r, c, v, text: `Hidden Single: il numero ${v} può andare solo in R${r + 1} C${c + 1} della riga ${unit + 1}.` };
      }
    }
  }
  const sol = solveGrid(g);
  if (!sol) return null;
  for (let r = 0; r < 9; r++) for (let c = 0; c < 9; c++) {
    if (g[r][c] === 0) return { r, c, v: sol[r][c], text: `Il solver offline inserisce ${sol[r][c]} in R${r + 1} C${c + 1}.` };
  }
  return null;
}

let popupTimer = null;
function showPopup(message, kind = 'info') {
  clearTimeout(popupTimer);
  popupRoot.innerHTML = `<div class="popup ${kind}">${esc(message)}</div>`;
  const popup = popupRoot.firstElementChild;
  requestAnimationFrame(() => popup.classList.add('show'));
  popupTimer = setTimeout(() => {
    popup.classList.remove('show');
    setTimeout(() => { if (popupRoot.firstElementChild === popup) popupRoot.innerHTML = ''; }, 220);
  }, kind === 'bad' ? 4000 : 3000);
}

function showBusy(message) {
  clearTimeout(popupTimer);
  popupRoot.innerHTML = `<div class="popup info busy">${esc(message)}</div>`;
  requestAnimationFrame(() => popupRoot.firstElementChild?.classList.add('show'));
}

function updateBusy(message) {
  const popup = popupRoot.firstElementChild;
  if (popup && popup.classList.contains('busy')) popup.textContent = message;
}

function hideBusy() {
  clearTimeout(popupTimer);
  popupRoot.innerHTML = '';
}

function closeModal() {
  if (cameraStream) stopCamera();
  modalRoot.innerHTML = '';
}

function stopCamera() {
  cameraStream?.getTracks().forEach(track => track.stop());
  cameraStream = null;
}

function openCameraModal() {
  if (!navigator.mediaDevices?.getUserMedia) {
    showPopup('Fotocamera non disponibile: usa “Scegli dalla galleria” o apri il sito su HTTPS.', 'bad');
    return;
  }
  modalRoot.innerHTML = `
    <div class="modal-backdrop">
      <div class="modal camera-modal">
        <h3>Inquadra il Sudoku</h3>
        <video id="cameraVideo" autoplay playsinline muted></video>
        <div class="modal-actions">
          <button class="btn" data-camera="capture">Acquisisci</button>
          <button class="btn ghost" data-camera="close">Chiudi</button>
        </div>
      </div>
    </div>`;

  const video = document.getElementById('cameraVideo');
  navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' }, audio: false })
    .then(stream => {
      if (!document.body.contains(video)) { stream.getTracks().forEach(t => t.stop()); return; }
      cameraStream = stream;
      video.srcObject = stream;
      video.play().catch(() => {});
    })
    .catch(() => {
      closeModal();
      showPopup('Permesso fotocamera negato. Puoi usare “Scegli dalla galleria”.', 'bad');
    });

  modalRoot.querySelector('[data-camera="close"]').onclick = closeModal;
  modalRoot.querySelector('[data-camera="capture"]').onclick = () => {
    if (!video.videoWidth) { showPopup('Attendi che la fotocamera sia pronta.', 'info'); return; }
    const canvas = document.createElement('canvas');
    const scale = Math.min(1, 1600 / Math.max(video.videoWidth, video.videoHeight));
    canvas.width = Math.round(video.videoWidth * scale);
    canvas.height = Math.round(video.videoHeight * scale);
    canvas.getContext('2d').drawImage(video, 0, 0, canvas.width, canvas.height);
    const dataUrl = canvas.toDataURL('image/jpeg', 0.9);
    closeModal();
    setCapturedImage(dataUrl);
  };
  modalRoot.querySelector('.modal-backdrop').onclick = e => {
    if (e.target.classList.contains('modal-backdrop')) closeModal();
  };
}

function openGalleryPicker() {
  const input = document.createElement('input');
  input.type = 'file';
  input.accept = 'image/*';
  input.style.display = 'none';
  input.addEventListener('change', () => {
    const file = input.files?.[0];
    input.remove();
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => setCapturedImage(String(reader.result));
    reader.onerror = () => showPopup('Impossibile leggere l’immagine.', 'bad');
    reader.readAsDataURL(file);
  });
  document.body.appendChild(input);
  input.click();
}

function setCapturedImage(dataUrl) {
  capturedImage = dataUrl;
  sudokuMessage = 'Immagine caricata. Premi “Analizza Sudoku”.';
  showPopup('Immagine caricata. Premi “Analizza Sudoku”.', 'info');
  render();
}

function loadTesseract() {
  if (window.Tesseract) return Promise.resolve(window.Tesseract);
  if (tesseractPromise) return tesseractPromise;
  tesseractPromise = new Promise((resolve, reject) => {
    const script = document.createElement('script');
    script.src = 'https://cdn.jsdelivr.net/npm/tesseract.js@5/dist/tesseract.min.js';
    script.onload = () => window.Tesseract ? resolve(window.Tesseract) : reject(new Error('Tesseract non caricato'));
    script.onerror = () => reject(new Error('Tesseract non raggiungibile'));
    document.head.appendChild(script);
  }).catch(err => { tesseractPromise = null; throw err; });
  return tesseractPromise;
}

function getImageSize(src) {
  return new Promise(resolve => {
    const img = new Image();
    img.onload = () => resolve({ w: img.naturalWidth, h: img.naturalHeight });
    img.onerror = () => resolve({ w: 0, h: 0 });
    img.src = src;
  });
}

function parseOcrResult(result, imageSize = null) {
  const grid = emptyGrid();
  const detections = [];
  (result?.data?.words || []).forEach(word => {
    const chars = String(word.text || '').replace(/\D/g, '').split('').filter(d => d !== '0');
    if (!chars.length || !word.bbox) return;
    const bbox = word.bbox;
    chars.forEach((digit, i) => {
      detections.push({
        digit: Number(digit),
        x: bbox.x0 + (bbox.x1 - bbox.x0) * ((i + 0.5) / chars.length),
        y: (bbox.y0 + bbox.y1) / 2
      });
    });
  });

  const clamp = (v, min, max) => Math.min(max, Math.max(min, v));
  if (detections.length) {
    const xs = detections.map(d => d.x);
    const ys = detections.map(d => d.y);
    const minX = Math.min(...xs);
    const maxX = Math.max(...xs);
    const minY = Math.min(...ys);
    const maxY = Math.max(...ys);
    const padX = Math.max(8, (maxX - minX) / 18);
    const padY = Math.max(8, (maxY - minY) / 18);
    const sparse = detections.length < 20;
    const smallSpan = imageSize?.w > 0 &&
      ((maxX - minX) < imageSize.w * 0.4 || (maxY - minY) < imageSize.h * 0.4);
    const useImageBounds = imageSize?.w > 0 && (sparse || smallSpan);
    const left = useImageBounds ? imageSize.w * 0.05 : minX - padX;
    const top = useImageBounds ? imageSize.h * 0.05 : minY - padY;
    const width = useImageBounds ? imageSize.w * 0.9 : Math.max(1, (maxX - minX) + padX * 2);
    const height = useImageBounds ? imageSize.h * 0.9 : Math.max(1, (maxY - minY) + padY * 2);
    detections.forEach(d => {
      const col = clamp(Math.floor(((d.x - left) / width) * 9), 0, 8);
      const row = clamp(Math.floor(((d.y - top) / height) * 9), 0, 8);
      if (grid[row][col] === 0) grid[row][col] = d.digit;
    });
  }

  let count = grid.flat().filter(v => v !== 0).length;
  if (count < 10) {
    const digits = String(result?.data?.text || '')
      .replace(/0/g, '')
      .replace(/\D/g, '')
      .slice(0, 81)
      .split('')
      .map(Number);
    digits.forEach((v, i) => { grid[Math.floor(i / 9)][i % 9] = v; });
    count = digits.length;
  }
  return { grid, count };
}

async function runOcr() {
  if (!capturedImage) { showPopup('Carica prima un’immagine.', 'bad'); return; }
  showBusy('Lettura OCR in corso…');
  try {
    const Tesseract = await loadTesseract();
    updateBusy('OCR: caricamento del modello…');
    const result = await Tesseract.recognize(capturedImage, 'eng', {
      logger: m => {
        if (m.status === 'recognizing text') {
          updateBusy(`OCR: ${Math.round((m.progress || 0) * 100)}%`);
        }
      }
    });
    const imageSize = await getImageSize(capturedImage);
    const parsed = parseOcrResult(result, imageSize);
    hideBusy();
    sudokuGrid = parsed.grid;
    sudokuSolution = null;
    sudokuHighlight = null;
    sudokuMessage = parsed.count
      ? `OCR: letti ${parsed.count} numeri. Controlla la griglia e correggi se serve.`
      : 'OCR: nessun numero riconosciuto. Inseriscili a mano nella griglia.';
    render();
    showPopup(parsed.count ? `OCR completato: ${parsed.count} numeri riconosciuti.` : 'Nessun numero riconosciuto: compila a mano.', parsed.count ? 'info' : 'bad');
  } catch (err) {
    hideBusy();
    showPopup('OCR non disponibile. Controlla la connessione e riprova, oppure compila a mano.', 'bad');
  }
}

function openInputModal(title, value, onOk) {
  modalRoot.innerHTML = `
    <div class="modal-backdrop">
      <div class="modal">
        <h3>${esc(title)}</h3>
        <input id="cellValue" type="number" min="0" max="9" inputmode="numeric" value="${value || ''}" />
        <div class="modal-actions">
          <button class="btn" data-modal="ok">OK</button>
          <button class="btn ghost" data-modal="cancel">Annulla</button>
        </div>
      </div>
    </div>`;
  const input = document.getElementById('cellValue');
  input.focus();
  input.select();
  modalRoot.querySelector('[data-modal="ok"]').onclick = () => {
    const v = Number(input.value);
    if (!Number.isInteger(v) || v < 0 || v > 9) { showPopup('Inserisci un valore da 0 a 9.', 'bad'); return; }
    closeModal();
    onOk(v);
  };
  modalRoot.querySelector('[data-modal="cancel"]').onclick = closeModal;
  modalRoot.querySelector('.modal-backdrop').onclick = e => { if (e.target.classList.contains('modal-backdrop')) closeModal(); };
}

function openTextModal(title, bodyHtml) {
  modalRoot.innerHTML = `
    <div class="modal-backdrop">
      <div class="modal">
        <h3>${esc(title)}</h3>
        <div style="font-size:14px;line-height:1.6;color:var(--muted)">${bodyHtml}</div>
        <div class="modal-actions"><button class="btn" data-modal="close">Ho capito</button></div>
      </div>
    </div>`;
  modalRoot.querySelector('[data-modal="close"]').onclick = closeModal;
  modalRoot.querySelector('.modal-backdrop').onclick = e => { if (e.target.classList.contains('modal-backdrop')) closeModal(); };
}

function renderGrid(grid, opts = {}) {
  const solution = opts.solution || null;
  const origin = opts.origin || null;
  let cells = '';
  for (let r = 0; r < 9; r++) {
    for (let c = 0; c < 9; c++) {
      const value = grid[r][c];
      const sol = solution ? solution[r][c] : 0;
      const display = value || sol || '';
      const isAi = sol !== 0 && (value === 0 || (opts.forceAi && origin && origin[r][c] === 0));
      const classes = ['cell'];
      if (value === 0) classes.push('empty');
      if (isAi) classes.push('ai');
      if (opts.selected && opts.selected.r === r && opts.selected.c === c) classes.push('selected');
      if (opts.highlight && opts.highlight.r === r && opts.highlight.c === c) classes.push('highlight');
      cells += `<button class="${classes.join(' ')}" data-act="${opts.action}" data-r="${r}" data-c="${c}" aria-label="Riga ${r + 1} colonna ${c + 1}">${display}</button>`;
    }
  }
  return `<div class="sudoku-grid">${cells}</div>`;
}

function renderNav() {
  const items = [
    { key: 'sudoku', label: 'Sudoku', icon: '🧩' },
    { key: 'lessons', label: 'Lezioni', icon: '🎓' },
    { key: 'generator', label: 'Generatore', icon: '🎲' },
    { key: 'app', label: 'App', icon: '📲' }
  ];
  const active = section === 'lesson' ? 'lessons' : section;
  return `<nav class="bottom-nav">${items.map(item => `
    <button class="nav-item ${active === item.key ? 'active' : ''}" data-act="nav" data-section="${item.key}">
      <span class="nav-icon">${item.icon}</span>
      <span class="nav-label">${item.label}</span>
    </button>`).join('')}</nav>`;
}

function renderSudoku() {
  return `
    <div class="header">
      <h1>AI Sudoku Vision</h1>
      <p>Scatta una foto, risolvi e impara il Sudoku.</p>
    </div>

    <div class="card app-banner">
      <div style="display:flex;align-items:center;gap:12px;margin-bottom:10px">
        <span style="font-size:28px">📲</span>
        <div style="flex:1">
          <strong style="color:var(--primary-light)">Esperienza completa</strong>
          <div style="color:var(--muted);font-size:12px;margin-top:2px">L'app Android è la scelta consigliata.</div>
        </div>
      </div>
      <button class="btn outline" data-act="nav" data-section="app">Scarica l'app</button>
    </div>

    <div class="card">
      <h2 class="card-title">Acquisisci il Sudoku</h2>
      <div class="row">
        <button class="btn" data-act="ocr-camera">Scatta foto</button>
        <button class="btn" data-act="ocr-gallery">Scegli dalla galleria</button>
      </div>
      <div class="row"><button class="btn" data-act="ocr-analyze" ${capturedImage ? '' : 'disabled'}>Analizza Sudoku (OCR)</button></div>
    </div>

    <div class="card grid-card">${renderGrid(sudokuGrid, { action: 'sudoku-cell', solution: sudokuSolution, selected: sudokuSelected, highlight: sudokuHighlight })}</div>

    <div class="legend">
      <span><i class="dot original"></i> Originali</span>
      <span><i class="dot ai"></i> Inserite dall’AI</span>
    </div>

    <div class="card">
      <h2 class="card-title">Azioni</h2>
      <div class="row">
        <button class="btn" data-act="sudoku-suggest">Suggerisci mossa</button>
        <button class="btn" data-act="sudoku-solve">Risolvi Sudoku</button>
      </div>
      ${sudokuSolution ? '<div class="row"><button class="btn" data-act="sudoku-explain">Spiegami</button></div>' : ''}
      <div class="row"><button class="btn ghost" data-act="sudoku-clear">Pulisci griglia</button></div>
    </div>

    <div class="explain-box ${sudokuMessage ? '' : 'empty'}">${esc(sudokuMessage)}</div>`;
}

function isUnlocked(index) {
  return index === 0 || saved.completed.includes(LESSONS[index - 1].title);
}

function renderLessons() {
  const done = saved.completed.length;
  return `
    <div class="header">
      <h1>Lezioni</h1>
      <p>Impara le tecniche del Sudoku, una lezione alla volta.</p>
    </div>

    <div class="card">
      <div style="display:flex;justify-content:space-between;align-items:center;gap:10px">
        <strong style="color:var(--accent)">XP: ${saved.xp}</strong>
        <small style="color:var(--muted)">${done}/${LESSONS.length} lezioni</small>
      </div>
      <div class="progress-track"><div class="progress-fill" style="width:${(done / LESSONS.length) * 100}%"></div></div>
    </div>

    <div>${LESSONS.map((lesson, index) => {
      const locked = !isUnlocked(index);
      const completed = saved.completed.includes(lesson.title);
      const status = locked ? 'Bloccata' : completed ? 'Completata' : 'Da fare';
      const statusClass = locked ? 'error' : completed ? 'success' : '';
      return `<button class="lesson-card ${completed ? 'done' : ''}" data-act="lesson-open" data-index="${index}" ${locked ? 'disabled' : ''}>
        <span class="lesson-num">${String(index + 1).padStart(2, '0')}</span>
        <span class="lesson-info">
          <strong>${esc(lesson.title)}</strong>
          <small>${locked ? 'Completa prima la lezione precedente.' : `${lesson.duration} min · ${lesson.questions.length} domande`}</small>
        </span>
        <span class="lesson-side">
          <span class="pill ${statusClass}">${status}</span>
          <span class="chev">›</span>
        </span>
      </button>`;
    }).join('')}</div>`;
}

function renderBlock(block) {
  if (block.type === 'section') {
    return `<div class="block">
      <div class="block-head"><span class="block-bar" style="background:${ACCENT[block.accent]}"></span><strong>${esc(block.title)}</strong></div>
      <p>${esc(block.body)}</p>
      <ul>${block.bullets.map(b => `<li>• ${esc(b)}</li>`).join('')}</ul>
    </div>`;
  }
  if (block.type === 'example') {
    return `<div class="callout" style="border:1px solid var(--primary)">
      <div class="label" style="color:var(--primary-light)">${esc(block.title)}</div>
      <p>${esc(block.body)}</p>
    </div>`;
  }
  return `<div class="callout" style="border:1px solid var(--success)">
    <div class="label" style="color:var(--success)">${esc(block.title)}</div>
    <p>${esc(block.body)}</p>
  </div>`;
}

function cleanAiText(input) {
  let value = String(input || '')
    .replace(/\r\n|\r/g, '\n')
    .replace(/\\n/g, '\n')
    .replace(/\\t/g, '    ')
    .trim();
  value = value
    .replace(/\*\*(.+?)\*\*/g, '$1')
    .replace(/__(.+?)__/g, '$1')
    .replace(/`([^`]+)`/g, '$1')
    .replace(/\[([^\]]+)\]\([^)]+\)/g, '$1')
    .replace(/\*([^*]+)\*/g, '$1')
    .replace(/_([^_]+)_/g, '$1')
    .replace(/&amp;/g, '&')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>');
  return value.replace(/[`*_]/g, '').trim();
}

function parseAiBlocks(raw) {
  const normalized = String(raw || '')
    .replace(/\r\n|\r/g, '\n')
    .replace(/\\n/g, '\n')
    .replace(/\\t/g, '    ');
  const blocks = [];
  const paragraph = [];

  function flushParagraph() {
    const text = paragraph.join(' ').trim();
    if (text) blocks.push({ type: 'paragraph', text });
    paragraph.length = 0;
  }

  normalized.split('\n').forEach(source => {
    const line = source.trim();
    if (!line || /^(-{3,}|\*{3,}|_{3,})$/.test(line)) { flushParagraph(); return; }

    let match = line.match(/^(#{1,6})\s+(.+)$/);
    if (match) {
      flushParagraph();
      blocks.push({ type: 'heading', text: cleanAiText(match[2]) });
      return;
    }

    match = line.match(/^(\d+)[.)]\s+(.+)$/);
    if (match) {
      flushParagraph();
      blocks.push({ type: 'numbered', number: match[1], text: cleanAiText(match[2]) });
      return;
    }

    match = line.match(/^[-•*]\s+(.+)$/);
    if (match) {
      flushParagraph();
      blocks.push({ type: 'bullet', text: cleanAiText(match[1]) });
      return;
    }

    paragraph.push(cleanAiText(line.replace(/^>\s?/, '')));
  });

  flushParagraph();
  return blocks;
}

function renderAiBlocks(blocks) {
  let html = '';
  let listOpen = false;
  function closeList() {
    if (listOpen) { html += '</ul>'; listOpen = false; }
  }

  blocks.forEach(block => {
    if (block.type === 'bullet' || block.type === 'numbered') {
      if (!listOpen) { html += '<ul class="ai-list">'; listOpen = true; }
      const marker = block.type === 'numbered' ? `${block.number}.` : '•';
      html += `<li><span class="bullet">${esc(marker)}</span><span>${esc(block.text)}</span></li>`;
      return;
    }
    closeList();
    if (block.type === 'heading') {
      html += `<div class="ai-heading"><span class="ai-bar"></span>${esc(block.text)}</div>`;
    } else {
      html += `<p class="ai-paragraph">${esc(block.text)}</p>`;
    }
  });
  closeList();
  return html;
}

function localDeepDive(lesson) {
  const blocks = [{ type: 'heading', text: 'Spiegazione rapida' }];
  lesson.blocks.forEach(block => {
    blocks.push({ type: 'heading', text: block.title });
    blocks.push({ type: 'paragraph', text: block.body });
    (block.bullets || []).forEach(item => blocks.push({ type: 'bullet', text: item }));
  });
  return blocks;
}

async function loadAiDeepDive(index) {
  const lesson = LESSONS[index];
  lessonState.aiLoading = true;
  lessonState.aiError = '';
  lessonState.aiBlocks = [];
  render();

  try {
    const response = await fetch('/api/deep-dive', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ topic: lesson.title })
    });
    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
      if (response.status === 503) {
        lessonState.aiBlocks = localDeepDive(lesson);
        lessonState.aiError = 'AI non configurata: ecco la spiegazione locale.';
        return;
      }
      throw new Error(data.error || 'AI non disponibile');
    }

    const blocks = parseAiBlocks(data.text || '');
    if (!blocks.length) throw new Error('Risposta AI vuota');
    lessonState.aiBlocks = blocks;
  } catch (_) {
    lessonState.aiBlocks = localDeepDive(lesson);
    lessonState.aiError = 'Approfondimento AI non disponibile: uso la spiegazione locale.';
  } finally {
    if (lessonState && lessonState.index === index) {
      lessonState.aiLoading = false;
      render();
    }
  }
}

function renderLesson() {
  const lesson = LESSONS[lessonState.index];
  const step = lessonState.phase === 'explanation' ? 1 : lessonState.phase === 'quiz' ? 2 : 3;
  const header = `
    <div class="topbar">
      <button class="icon-btn" data-act="lesson-back" aria-label="Indietro">‹</button>
      <h2>${esc(lesson.title)}</h2>
      <span class="pill primary">${step} / 3</span>
    </div>
    <div class="progress-track"><div class="progress-fill" style="width:${(step / 3) * 100}%"></div></div>
    <div style="height:14px"></div>`;

  if (lessonState.phase === 'explanation') {
    return header + `
      <div class="card step-card">
        <span class="pill primary">${esc(lesson.kicker)}</span>
        <div class="step-title">${esc(lesson.title)}</div>
        <div class="meta-row"><span class="pill">${esc(lesson.level)}</span><span class="pill">${lesson.duration} min</span></div>
      </div>
      <div class="card">
        <div class="objective-label">Obiettivo della lezione</div>
        <div class="objective-text">${esc(lesson.objective)}</div>
      </div>
      ${lesson.blocks.map(renderBlock).join('')}
      <button class="btn outline" data-act="lesson-ai">${lessonState.aiOpened ? 'Nascondi approfondimento' : 'Approfondimento AI'}</button>
      ${lessonState.aiOpened ? `<div class="ai-card">
        <div class="ai-heading"><span class="ai-bar"></span>Approfondimento AI</div>
        ${lessonState.aiLoading ? '<p class="ai-paragraph">Sto preparando un approfondimento…</p>' : ''}
        ${lessonState.aiError ? `<p class="ai-paragraph ai-error">${esc(lessonState.aiError)}</p>` : ''}
        ${!lessonState.aiLoading ? renderAiBlocks(lessonState.aiBlocks) : ''}
        ${!lessonState.aiLoading ? '<div class="row" style="margin-top:12px"><button class="btn ghost" data-act="lesson-ai-retry">Riprova</button></div>' : ''}
      </div>` : ''}
      <div style="height:12px"></div>
      <button class="btn" data-act="lesson-start-quiz">Inizia il quiz</button>`;
  }

  if (lessonState.phase === 'quiz') {
    const q = lesson.questions[lessonState.qIndex];
    const isLast = lessonState.qIndex === lesson.questions.length - 1;
    let options = q.options.map((opt, i) => {
      let cls = 'option';
      if (lessonState.answered) {
        if (i === q.correct) cls += ' correct';
        else if (i === lessonState.selected) cls += ' wrong';
      }
      return `<button class="${cls}" data-act="lesson-answer" data-option="${i}" ${lessonState.answered ? 'disabled' : ''}>${String.fromCharCode(65 + i)}) &nbsp; ${esc(opt)}</button>`;
    }).join('');
    let feedback = '';
    if (lessonState.answered) {
      const good = lessonState.selected === q.correct;
      feedback = `<div class="feedback ${good ? 'good' : 'bad'}">
        <strong>${good ? 'Corretto!' : 'Non esatto'}</strong>
        <p>${esc(q.explanation)}</p>
      </div>`;
    }
    return header + `
      <div class="card question-card">
        <div class="q-count">Domanda ${lessonState.qIndex + 1} di ${lesson.questions.length}</div>
        <div class="progress-track" style="margin-bottom:16px"><div class="progress-fill" style="width:${((lessonState.qIndex + 1) / lesson.questions.length) * 100}%"></div></div>
        <p class="q-text">${esc(q.prompt)}</p>
        <div class="options">${options}</div>
        ${feedback}
      </div>
      ${lessonState.answered ? `<button class="btn" data-act="lesson-next">${isLast ? 'Vedi il risultato' : 'Domanda successiva'}</button>` : ''}`;
  }

  const total = lesson.questions.length;
  const passed = lessonState.passed;
  return header + `
    <div class="card result-card">
      <div class="result-icon">${passed ? '🎉' : '💪'}</div>
      <div class="result-title">${passed ? 'Lezione completata!' : 'Ci sei quasi!'}</div>
      <div class="result-score">${lessonState.correct} risposte corrette su ${total}</div>
      <div class="result-xp">${lessonState.xp > 0 ? `+${lessonState.xp} XP guadagnati` : passed ? 'Lezione già completata' : 'Rivedi la spiegazione e riprova per sbloccare la prossima lezione.'}</div>
      <div class="result-actions">
        <button class="btn outline" data-act="lesson-retry">Riprova il quiz</button>
        <button class="btn ghost" data-act="lesson-review">Rivedi la spiegazione</button>
        <button class="btn" data-act="lesson-finish">Torna alle lezioni</button>
      </div>
    </div>`;
}

function renderGenerator() {
  const difficulties = ['Facile', 'Medio', 'Difficile'];
  return `
    <div class="header">
      <h1>Generatore</h1>
      <p>Genera un Sudoku nuovo e allenati.</p>
    </div>

    <div class="card gen-actions">
      <label for="genDifficulty" style="display:block;font-weight:700;margin-bottom:8px">Difficoltà</label>
      <select id="genDifficulty">
        ${difficulties.map((d, i) => `<option value="${i}" ${i === generatorDifficulty ? 'selected' : ''}>${d}</option>`).join('')}
      </select>
      <div style="height:12px"></div>
      <button class="btn" data-act="gen-new">Nuovo puzzle</button>
      <div class="row" style="margin-top:12px">
        <button class="btn" data-act="gen-check">Controlla</button>
        <button class="btn" data-act="gen-solution">Soluzione</button>
      </div>
      <div class="row" style="margin-top:12px"><button class="btn ghost" data-act="gen-reset">Pulisci</button></div>
    </div>

    <div class="card grid-card">${renderGrid(generatorCurrent, { action: 'gen-cell', solution: generatorSolution, origin: generatorPuzzle, forceAi: generatorViewSolution })}</div>
    <div class="status-text">${esc(generatorStatus)}</div>`;
}

function renderApp() {
  return `
    <div class="header">
      <h1>App Android</h1>
      <p>La scelta migliore per un’esperienza illimitata.</p>
    </div>

    <div class="card download-card">
      <span class="pill primary">CONSIGLIATA</span>
      <div class="step-title">SudokuVision sempre con te</div>
      <p class="ai-paragraph">Installa l’app per usare fotocamera, solver, generatore e lezioni in un’interfaccia nativa, senza i limiti del browser.</p>
      <a class="btn" href="SudokuVision.apk" download="SudokuVision.apk" aria-label="Scarica l'APK di SudokuVision">Scarica l’APK Android</a>
      <div class="row" style="margin-top:12px"><button class="btn ghost" data-act="nav" data-section="sudoku">Continua sul web</button></div>
    </div>

    <div class="card">
      <h2 class="card-title">Perché scegliere l’app</h2>
      <ul class="feature-list">
        <li><span>📸</span><div><strong>Fotocamera nativa</strong><small>Inquadra il Sudoku e analizzalo senza passare dal browser.</small></div></li>
        <li><span>⚡</span><div><strong>Solver e generatore offline</strong><small>Mosse, suggerimenti e puzzle unici disponibili anche senza rete.</small></div></li>
        <li><span>🎓</span><div><strong>Lezioni e progressi salvati</strong><small>XP, quiz e sblocco delle lezioni restano sul dispositivo.</small></div></li>
        <li><span>🌙</span><div><strong>Stesso tema scuro</strong><small>La stessa identica interfaccia che vedi qui, ottimizzata per Android.</small></div></li>
        <li><span>🔓</span><div><strong>Esperienza illimitata</strong><small>Tutte le funzioni sempre a portata di mano, senza i limiti del sito.</small></div></li>
      </ul>
    </div>

    <div class="card">
      <h2 class="card-title">Come installarla</h2>
      <ul class="install-steps">
        <li>Scarica l’APK sul telefono.</li>
        <li>Apri il file dal gestore download.</li>
        <li>Consenti “Installa da fonti sconosciute” quando richiesto.</li>
      </ul>
      <p class="ai-paragraph" style="margin-top:12px">Versione debug verificata · 6,7 MB</p>
      <div class="hash">SHA-256: 4EEA08AEBA609A3076FEB801EC4BCB5671CD89F9530A3F62BECA29A2C072356B</div>
    </div>

    <div class="callout" style="border:1px solid var(--primary)">
      <div class="label" style="color:var(--primary-light)">NOTA</div>
      <p>Il sito web rimane completo e utilizzabile: l’app è semplicemente l’opzione consigliata per chi vuole il massimo da SudokuVision.</p>
    </div>`;
}

function render(resetScroll = false) {
  const y = window.scrollY;
  let body = '';
  if (section === 'sudoku') body = renderSudoku();
  else if (section === 'lessons') body = renderLessons();
  else if (section === 'lesson') body = renderLesson();
  else if (section === 'generator') body = renderGenerator();
  else if (section === 'app') body = renderApp();
  app.innerHTML = `<div class="content">${body}</div>${renderNav()}`;
  window.scrollTo(0, resetScroll ? 0 : y);
}

function startQuiz() {
  lessonState.phase = 'quiz';
  lessonState.qIndex = 0;
  lessonState.correct = 0;
  lessonState.answered = false;
  lessonState.selected = null;
  render(true);
}

function finishLesson() {
  const lesson = LESSONS[lessonState.index];
  const total = lesson.questions.length;
  const passed = lessonState.correct >= Math.ceil(total / 2);
  let xp = 0;
  if (passed && !saved.completed.includes(lesson.title)) {
    xp = 10 + lessonState.correct * 5;
    saved.xp += xp;
    saved.completed.push(lesson.title);
    saved.scores[lessonState.index] = lessonState.correct;
    saveState();
  } else if (passed) {
    saved.scores[lessonState.index] = Math.max(saved.scores[lessonState.index] || 0, lessonState.correct);
    saveState();
  }
  lessonState.phase = 'result';
  lessonState.passed = passed;
  lessonState.xp = xp;
  render(true);
}

function generateGenerator() {
  generatorStatus = 'Generazione in corso…';
  render();
  setTimeout(() => {
    const count = [36, 46, 54][generatorDifficulty];
    const result = generatePuzzle(count);
    generatorPuzzle = result.puzzle;
    generatorSolution = result.solution;
    generatorCurrent = cloneGrid(result.puzzle);
    generatorViewSolution = false;
    generatorStatus = 'Nuovo puzzle generato.';
    render();
  }, 40);
}

app.addEventListener('change', e => {
  if (e.target.id === 'genDifficulty') generatorDifficulty = Number(e.target.value);
});

app.addEventListener('click', e => {
  const el = e.target.closest('[data-act]');
  if (!el) return;
  const act = el.dataset.act;

  if (act === 'nav') {
    section = el.dataset.section;
    if (section === 'generator' && !isFull(generatorPuzzle)) generateGenerator();
    render(true);
    return;
  }

  if (act === 'ocr-camera') { openCameraModal(); return; }
  if (act === 'ocr-gallery') { openGalleryPicker(); return; }
  if (act === 'ocr-analyze') { runOcr(); return; }

  if (act === 'sudoku-cell') {
    const r = Number(el.dataset.r);
    const c = Number(el.dataset.c);
    sudokuSelected = { r, c };
    render();
    openInputModal(`Cella R${r + 1}, C${c + 1}`, sudokuGrid[r][c] || '', v => {
      sudokuGrid = sudokuGrid.map(row => row.slice());
      sudokuGrid[r][c] = v;
      sudokuSolution = null;
      sudokuHighlight = null;
      sudokuMessage = 'Griglia aggiornata. Risolvi quando vuoi.';
      render();
    });
    return;
  }

  if (act === 'sudoku-solve') {
    if (!isGridValid(sudokuGrid)) { showPopup('La griglia contiene conflitti. Correggili prima di risolvere.', 'bad'); return; }
    const sol = solveGrid(sudokuGrid);
    if (!sol) { showPopup('Sudoku non risolvibile con le cifre attuali.', 'bad'); return; }
    sudokuSolution = sol;
    sudokuMessage = 'Sudoku risolto! Premi “Spiegami” per la spiegazione.';
    sudokuHighlight = null;
    render();
    return;
  }

  if (act === 'sudoku-suggest') {
    const hint = findHint(sudokuGrid);
    if (!hint) { showPopup('Nessuna mossa disponibile.', 'info'); return; }
    sudokuHighlight = { r: hint.r, c: hint.c };
    sudokuMessage = hint.text;
    render();
    return;
  }

  if (act === 'sudoku-clear') {
    sudokuGrid = emptyGrid();
    sudokuSolution = null;
    sudokuSelected = null;
    sudokuHighlight = null;
    sudokuMessage = 'Griglia pulita.';
    render();
    return;
  }

  if (act === 'sudoku-explain') {
    openTextModal('Come ho risolto', `
      <p style="margin-top:0">Ho applicato le tecniche viste nelle lezioni:</p>
      <ul style="padding-left:18px;margin:8px 0">
        <li>eliminazione per riga, colonna e blocco;</li>
        <li>Naked Single, quando una cella aveva un solo candidato;</li>
        <li>Hidden Single, quando un numero aveva una sola posizione possibile.</li>
      </ul>
      <p>Le celle verdi sono quelle inserite dal solver offline.</p>`);
    return;
  }

  if (act === 'lesson-open') {
    const index = Number(el.dataset.index);
    if (!isUnlocked(index)) { showPopup('Completa prima la lezione precedente.', 'bad'); return; }
    lessonState = { index, phase: 'explanation', qIndex: 0, correct: 0, answered: false, selected: null, aiOpened: false, aiLoading: false, aiBlocks: [], aiError: '' };
    section = 'lesson';
    render(true);
    return;
  }
  if (act === 'lesson-back') { section = 'lessons'; render(true); return; }
  if (act === 'lesson-ai') {
    lessonState.aiOpened = !lessonState.aiOpened;
    if (lessonState.aiOpened) loadAiDeepDive(lessonState.index);
    else render();
    return;
  }
  if (act === 'lesson-ai-retry') { loadAiDeepDive(lessonState.index); return; }
  if (act === 'lesson-start-quiz') { startQuiz(); return; }
  if (act === 'lesson-answer') {
    if (!lessonState || lessonState.phase !== 'quiz' || lessonState.answered) return;
    const option = Number(el.dataset.option);
    const q = LESSONS[lessonState.index].questions[lessonState.qIndex];
    lessonState.answered = true;
    lessonState.selected = option;
    if (option === q.correct) lessonState.correct++;
    render();
    return;
  }
  if (act === 'lesson-next') {
    if (lessonState.qIndex < LESSONS[lessonState.index].questions.length - 1) {
      lessonState.qIndex++;
      lessonState.answered = false;
      lessonState.selected = null;
      render();
    } else finishLesson();
    return;
  }
  if (act === 'lesson-retry') { startQuiz(); return; }
  if (act === 'lesson-review') { lessonState.phase = 'explanation'; lessonState.aiOpened = false; lessonState.aiBlocks = []; lessonState.aiError = ''; render(true); return; }
  if (act === 'lesson-finish') { section = 'lessons'; render(true); return; }

  if (act === 'gen-cell') {
    const r = Number(el.dataset.r);
    const c = Number(el.dataset.c);
    if (generatorPuzzle[r][c] !== 0) return;
    openInputModal(`Cella R${r + 1}, C${c + 1}`, generatorCurrent[r][c] || '', v => {
      generatorCurrent = generatorCurrent.map(row => row.slice());
      generatorCurrent[r][c] = v;
      generatorViewSolution = false;
      render();
    });
    return;
  }
  if (act === 'gen-new') { generateGenerator(); return; }
  if (act === 'gen-reset') {
    generatorCurrent = cloneGrid(generatorPuzzle);
    generatorViewSolution = false;
    generatorStatus = '';
    showPopup('Griglia ripulita.', 'info');
    render();
    return;
  }
  if (act === 'gen-solution') {
    generatorCurrent = cloneGrid(generatorSolution);
    generatorViewSolution = true;
    generatorStatus = 'Soluzione mostrata.';
    render();
    return;
  }
  if (act === 'gen-check') {
    if (!isGridValid(generatorCurrent)) showPopup('Ci sono conflitti nella griglia. Correggi i numeri.', 'bad');
    else if (isFull(generatorCurrent) && gridsEqual(generatorCurrent, generatorSolution)) showPopup('Sudoku completato correttamente. Ottimo lavoro!', 'good');
    else if (isFull(generatorCurrent)) showPopup('La griglia è completa ma non è la soluzione corretta.', 'bad');
    else showPopup('Nessun conflitto: continua a compilare.', 'info');
    return;
  }
});

if (!isFull(generatorPuzzle)) {
  const result = generatePuzzle(46);
  generatorPuzzle = result.puzzle;
  generatorSolution = result.solution;
  generatorCurrent = cloneGrid(result.puzzle);
}
render(true);
