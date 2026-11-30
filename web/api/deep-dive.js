const MODEL = 'gemini-3-flash-preview';
const ENDPOINT = `https://generativelanguage.googleapis.com/v1beta/models/${MODEL}:generateContent`;

function buildPrompt(topic) {
  return `Sei un tutor di Sudoku. Spiega in italiano, in modo semplice e didattico (stile Duolingo, massimo 120 parole), l'argomento: "${topic}".

Regole di formattazione OBBLIGATORIE:
- usa solo testo semplice, senza Markdown;
- non usare asterischi, cancelletti, backtick, parentesi quadre o emoji;
- inizia con un titolo breve scritto su una riga da solo;
- poi scrivi da 2 a 4 paragrafi brevi, separati da una riga vuota;
- se servono esempi o passaggi, usa elenchi con "- " all'inizio della riga;
- non usare JSON e non aggiungere commenti fuori dalla spiegazione.`;
}

module.exports = async function handler(req, res) {
  res.setHeader('Cache-Control', 'no-store');

  if (req.method !== 'POST') {
    res.setHeader('Allow', 'POST');
    return res.status(405).json({ error: 'Metodo non consentito' });
  }

  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    return res.status(503).json({ error: 'AI non configurata' });
  }

  let topic = 'Sudoku';
  try {
    const body = typeof req.body === 'string' ? JSON.parse(req.body) : (req.body || {});
    topic = String(body.topic || '').trim().slice(0, 160) || 'Sudoku';
  } catch (_) {
    // use default topic
  }

  try {
    const response = await fetch(ENDPOINT, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'x-goog-api-key': apiKey
      },
      body: JSON.stringify({
        contents: [{ parts: [{ text: buildPrompt(topic) }] }],
        generationConfig: {
          temperature: 0.4,
          maxOutputTokens: 400
        }
      })
    });

    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
      return res.status(502).json({ error: 'Servizio AI non disponibile' });
    }

    const text = (data.candidates?.[0]?.content?.parts || [])
      .map(part => part.text || '')
      .join('')
      .trim();

    if (!text) {
      return res.status(502).json({ error: 'Risposta AI vuota' });
    }

    return res.status(200).json({ text });
  } catch (_) {
    return res.status(502).json({ error: 'Servizio AI non raggiungibile' });
  }
};
