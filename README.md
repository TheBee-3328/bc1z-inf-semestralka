# TheBee Trading Journal

<a href="https://0rwx.com"><picture><source srcset="https://raw.githubusercontent.com/NamtaoProductions/0rwx.com/main/static/AI-R-dark.svg" media="(prefers-color-scheme: dark)"><img src="https://raw.githubusercontent.com/NamtaoProductions/0rwx.com/main/static/AI-R-light.svg" alt="AI:R" height="28"></picture></a>
&nbsp;
<a href="https://0rwx.com"><picture><source srcset="https://raw.githubusercontent.com/NamtaoProductions/0rwx.com/main/static/AI-W-dark.svg" media="(prefers-color-scheme: dark)"><img src="https://raw.githubusercontent.com/NamtaoProductions/0rwx.com/main/static/AI-W-light.svg" alt="AI:W" height="28"></picture></a>

Semestrálna práca (1. ročník bakalárskeho štúdia; Zimný semester / informatika) — Trading Journal

## Štruktúra projektu

```
.
├── src/
│   ├── Main.java               # vstupný bod aplikácie
│   ├── View/                   # desktopové GUI (Java Swing)
│   ├── Controller/             # riadenie pohľadov (volá Service)
│   ├── Service/                # business logika
│   ├── Repository/             # rozhrania + JSON implementácie
│   ├── Storage/                # práca so súbormi
│   ├── Model/                  # entity, enumy, DTO, filtre
│   └── Parser/                 # CSV parser pre import obchodov
├── test/                       # regresné testy a test runner
├── UML.frip2                   # UMLFri2 class diagram
├── README.md
├── AI_USAGE.md                 # podrobný prehľad použitia AI nástrojov
└── LICENSE
```

## Vrstvy (zdola nahor)

| Vrstva | Balík | Úloha |
|--------|--------|--------|
| Model | `Model` | entity (`Trade`, `Account`), enumy, DTO (`DashboardStatistics`, `EquityPoint`), filtre (`TradeFilter`) |
| Storage | `Storage` | čítanie a zápis JSON súborov (`JsonStorage`) |
| Parser | `Parser` | parsovanie a detekcia formátu CSV súborov (`CsvParser`) |
| Repository | `Repository` | perzistencia dát (interface + JSON implementácie) |
| Service | `Service` | validácia, CRUD, štatistiky, equity/drawdown, import |
| Controller | `Controller` | riadenie pohľadov a volanie služieb |
| View | `View` | Java Swing desktopové GUI (`MainFrame`, Dashboard, Obchody, Analytika, Účty, dialógy, equity graf) |

## Hotové vetvy (backend)

### Trade vetva

```
TradeController
    └── TradeService
            ├── Trade / TradeFilter / enumy
            └── TradeRepository (interface)
                    └── JsonTradeRepository
                            └── JsonStorage
```

- Obchody sa ukladajú do `trades/{accountId}.json`
- `TradeDirection`: `LONG`, `SHORT`
- `TradeStatus`: `OPEN`, `CLOSED`
- `TradingSession`: `ASIAN`, `LONDON`, `NEW_YORK`, `OTHER`
- Validácia vstupov, automatický výpočet PnL pri uzavretých obchodoch, filtrovanie cez `TradeFilter`

### Account vetva

```
AccountController
    └── AccountService
            ├── Account
            ├── AccountRepository (interface)
            │       └── JsonAccountRepository
            │               └── JsonStorage
            └── TradeRepository   # zostatok + mazanie obchodov s účtom
```

- Účty sa ukladajú do `accounts.json`
- `calculateBalance` = `initialBalance` + PnL uzavretých obchodov
- Mazanie účtu zároveň zmaže všetky jeho obchody (cascade delete)

### Statistics & Drawdown vetva

```
DashboardController / AnalyticsController
    ├── StatisticsService
    │       ├── Trade (vstup: zoznam obchodov)
    │       └── DashboardStatistics (DTO výstup)
    └── DrawdownService
            ├── Trade (vstup: zoznam obchodov + počiatočný zostatok)
            └── EquityPoint (body equity krivky)
```

- Počíta len `CLOSED` obchody
- `StatisticsService`: `winRate` (v %), `profitFactor`, `netProfit`, `calculateDashboardStatistics` (total / winning / losing, average win / loss)
- `DrawdownService`: `calculateEquityCurve` (chronologická equity krivka), `calculateMaxDrawdown`, `calculateCurrentDrawdown`
- `AnalyticsController`: filtrovanie obchodov a metrík podľa časového obdobia (`filterByPeriod`)
- `MainController`: prepínanie pohľadov a obnova dát (`showDashboard`, `showTrades`, `showAnalytics`, `showAccounts`)

### Import vetva

```
ImportService
    ├── CsvParser        # detekcia formátu + parsovanie CSV na List<Trade>
    └── TradeService     # validácia a uloženie importovaných obchodov
```

- Podporuje oddeľovače `,`, `;`, `\t`, úvodzovky okolo hodnôt, viaceré formáty dátumov a aliasy `BUY`/`SELL`
- `previewImport` vráti náhľad obchodov pred uložením, `validateImportData` overí všetky položky, `importTrades` priradí `accountId` a uloží obchody

## Asociácie (stručne)

- **MainController → pod-controllery** — prepínanie pohľadov a refresh dát
- **Controller → Service** — UI nepracuje priamo so súbormi
- **Service → Repository (interface)** — service nevie o JSON detailoch
- **Json*Repository → JsonStorage** — spoločné I/O
- **Json*Repository implements *Repository** — výmena úložiska bez zmeny service
- **Trade → Account** — cez `accountId` (kompozícia v UML)
- **AccountService → TradeRepository** — výpočet balance / cascade delete
- **StatisticsService → DashboardStatistics** — DTO so súhrnom štatistík
- **DrawdownService → EquityPoint** — body equity krivky pre výpočet drawdownu
- **ImportService → CsvParser / TradeService** — parsovanie, validácia a uloženie importu

## Spustenie (JDK 21, bez externých závislostí)

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out Main
```

## Verzie

- **`1.0.0`** — kompletná aplikácia: backend + Java Swing desktopové GUI (Dashboard s KPI kartami a interaktívnou equity krivkou, správa obchodov s filtrovaním a poznámkami, Analytika podľa obdobia a session/smeru, správa účtov, CSV import s náhľadom a validáciou)
- **`0.1.0`** — kompletný backend (Trade, Account, Statistics, Drawdown, CSV Import, Controllery)

---

## AI Usage

Pri vývoji projektu boli použité AI nástroje v rozsahu úrovní **R (READ)** a **W (WRITE)** podľa štandardu [0rwx.com](https://0rwx.com):

| Označenie | Úroveň | Význam | Kde bolo použité v projekte |
|-----------|--------|--------|-----------------------------|
| <a href="https://0rwx.com"><picture><source srcset="https://raw.githubusercontent.com/NamtaoProductions/0rwx.com/main/static/AI-R-dark.svg" media="(prefers-color-scheme: dark)"><img src="https://raw.githubusercontent.com/NamtaoProductions/0rwx.com/main/static/AI-R-light.svg" alt="AI:R" height="28"></picture></a> | **R — READ** (*AI Inspired / „I make“*) | AI má prístup iba na čítanie — slúži ako konzultácia, návrh riešení, kontrola alebo inšpirácia, výsledný kód je písaný a upravovaný manuálne | Hlavná časť backend logiky (entity v `Model`, služby, repozitáre, controllery), návrh architektúry, konzultácie a dokumentácia |
| <a href="https://0rwx.com"><picture><source srcset="https://raw.githubusercontent.com/NamtaoProductions/0rwx.com/main/static/AI-W-dark.svg" media="(prefers-color-scheme: dark)"><img src="https://raw.githubusercontent.com/NamtaoProductions/0rwx.com/main/static/AI-W-light.svg" alt="AI:W" height="28"></picture></a> | **W — WRITE** (*AI Collaboration / „I fix“*) | AI priamo generuje alebo upravuje časti kódu, ktoré sú následne prečítané, skontrolované a doladené autorom | Automaticky generované a AI-asistované moduly: Swing frontend (`src/View/`, `src/Main.java`), `CsvParser`, `DrawdownService`, `AnalyticsController`, pomocné JSON metódy, kostra tried z UML, spúšťacie skripty (`run.sh`, `run.bat`), `.gitignore` a automatické dopĺňanie v editore |

Podrobný zoznam použitých nástrojov (**Zed editor** na Tab auto-completions, **Cursor** a **Antigravity** v Zed na generovanie kódu, **ChatGPT** na konzultácie), súborov a metód nájdeš v [`AI_USAGE.md`](./AI_USAGE.md). Časť Git commitov pri úprave súborov úrovne **AI:W** bola automatizovaná AI agentom pod dohľadom autora.

---

## License

This project is licensed under the **MIT License** with the **Commons Clause**

- Forking, modification, self-hosting, and ordinary use: allowed  
- **Selling** the software, or paid hosting/services whose value derives substantially from this software: **not allowed**  
- This is **not** OSI Open Source (because of the Commons Clause)

Full license text: [`LICENSE`](./LICENSE)  
MIT: <https://opensource.org/licenses/MIT>  
Commons Clause: <https://commonsclause.com/>
