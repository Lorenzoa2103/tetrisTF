# tetrisTF

<div align="center">
	<img src="assets/tf_logo_1.png" alt="Logo TecnoFerrari" width="520">
	<h2>Un gioco di blocchi, con un tocco TecnoFerrari</h2>
	<p>Un progetto desktop realizzato in Python e Pygame.</p>
</div>

## Panoramica

tetrisTF e un gioco ispirato al classico puzzle a tetramini. I pezzi scendono su una griglia, si possono spostare e ruotare, e le righe complete vengono rimosse. L'interfaccia include un'anteprima del pezzo successivo e un braccio robotico animato che lo accompagna nell'area di gioco.

## Funzionalita

- Griglia di gioco da 10 colonne per 20 righe.
- Sette forme di tetramino, con rotazione e collisioni.
- Discesa progressiva dei pezzi e caduta rapida su comando.
- Indicatore della posizione di atterraggio del pezzo attivo.
- Anteprima del pezzo successivo e animazione di trasferimento.
- Conteggio delle righe completate e schermata di fine partita.
- Logo grafico con immagine incorporata di fallback e resa testuale come ultima risorsa.

## Requisiti

- Python 3
- Dipendenze runtime elencate in [`requirements.txt`](requirements.txt)

## Installazione e avvio

Clona il repository e apri la cartella del progetto nel terminale. Crea e attiva un ambiente virtuale:

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
```

Su macOS o Linux, attiva l'ambiente con:

```sh
source .venv/bin/activate
```

Installa le dipendenze e avvia il gioco dalla directory principale:

```sh
python -m pip install -r requirements.txt
python -m src.main
```

In VS Code, seleziona l'interprete `.venv` e avvia `src/main.py`, oppure esegui il comando `python -m src.main` dal terminale integrato.

## Controlli

| Tasto | Azione |
| --- | --- |
| Freccia sinistra | Sposta il pezzo a sinistra |
| Freccia destra | Sposta il pezzo a destra |
| Freccia su | Ruota il pezzo |
| Freccia giu | Fa scendere il pezzo di una riga |
| Spazio | Caduta rapida; riavvia dopo il game over |
| R | Riavvia dopo il game over |

## Struttura del progetto

```text
.
|-- assets/              # Logo e risorse grafiche
|-- src/
|   |-- main.py          # Entry point del programma
|   |-- game.py          # Controller, input e ciclo di gioco
|   |-- game_state.py    # Stato della partita
|   |-- game_view.py     # Rendering Pygame e animazioni
|   |-- grid.py          # Griglia, collisioni e righe complete
|   |-- piece.py         # Pezzi e rotazione
|   |-- shapes.py        # Matrici dei sette tetramini
|   |-- gravity.py       # Progressione della caduta
|   `-- config.py        # Dimensioni e parametri grafici
|-- requirements.txt
`-- tetrisTF.spec        # Configurazione PyInstaller
```

Il codice e organizzato in moduli: `Game` coordina stato e aggiornamenti, `Grid` gestisce collisioni e righe, `Gravity` calcola la discesa e `GameView` disegna la partita. L'entry point e protetto da `if __name__ == "__main__"`, quindi importare `src.main` non avvia automaticamente la finestra.

## Utilizzo da Python

Il controller puo essere importato da un altro modulo:

```python
from src.game import Game

game = Game()
game.start()
```

`Game.start()` inizializza Pygame e gestisce il proprio ciclo eventi fino alla chiusura della finestra. Per incorporare il gioco nel ciclo grafico di un'altra applicazione, occorre integrare separatamente aggiornamento e rendering invece di chiamare `start()`.

## Creazione dell'eseguibile

Per generare l'eseguibile Windows definito nella spec, installa PyInstaller nell'ambiente virtuale ed esegui:

```powershell
python -m pip install pyinstaller
python -m PyInstaller tetrisTF.spec
```

L'eseguibile viene creato in `dist/`. Le cartelle `build/` e `dist/` sono prodotti generati e non fanno parte dei sorgenti.