# AI Usage

Tento dokument eviduje podrobné použitie AI nástrojov pri vývoji tohto projektu. Zoznam je priebežne aktualizovaný podľa postupu vývoja

## Použité AI nástroje

- **Zed editor** — priebežné Tab auto-completions (dopĺňanie kódu v editore)
- **Cursor (v Zed)** a **Antigravity (v Zed)** — generovanie a úprava kódu (`AI:W`)
- **ChatGPT** — konzultácie, návrh riešení a diskusia nad architektúrou (`AI:R`)

## Súbory vytvorené alebo upravené s pomocou AI

| Súbor | Typ použitia | Detail |
|-------|--------------|--------|
| [`.gitignore`](./.gitignore) | Generovanie súboru | Vygenerovanie štandardných pravidiel pre Java projekty (kompilované `.class` súbory, archívy, JVM crash logy, výstupy Maven/Gradle, konfigurácie IDE a OS súbory) |
| [`src/Parser/CsvParser.java`](./src/Parser/CsvParser.java) | Implementácia triedy | Kompletná implementácia CSV parsera — detekcia oddeľovača (`,`, `;`, `\t`), normalizácia hlavičiek, rozdelenie riadkov, parsovanie čísel a viacerých formátov dátumov, aliasy `BUY`/`SELL` a mapovanie na objekty `Trade` |
| [`src/Service/DrawdownService.java`](./src/Service/DrawdownService.java) | Implementácia triedy | Implementácia výpočtu chronologickej equity krivky (`calculateEquityCurve` vrátane zoradenia uzavretých obchodov), maximálneho drawdownu (`calculateMaxDrawdown`) a aktuálneho drawdownu (`calculateCurrentDrawdown`) |
| [`src/Controller/AnalyticsController.java`](./src/Controller/AnalyticsController.java) | Implementácia triedy | Implementácia filtrovania obchodov podľa časového intervalu (`filterByPeriod`, `filterByDateRange`) a prepočtu analytických metrík (`refreshAnalytics`) |
| [`src/Main.java`](./src/Main.java) & [`src/View/`](./src/View/) | Implementácia frontendu | Kompletné desktopové GUI v Java Swing (`MainFrame`, `DashboardPanel`, `TradesPanel`, `AnalyticsPanel`, `AccountsPanel`, `EquityChartPanel`, `StatCard`, `TradeTableModel`, `TradeDialog`, `AccountDialog`, `ImportCsvDialog`, `Theme`) |
| [`run.sh`](./run.sh) & [`run.bat`](./run.bat) | Generovanie skriptov (`AI:W`) | Spúšťacie skripty pre Linux/macOS a Windows (spustenie `.jar` alebo kompilácia a spustenie z `src/`) |

## Konkrétne metódy a časti kódu vypracované s pomocou AI

Nasledujúce súbory boli napísané primárne manuálne, avšak vybrané zložitejšie metódy boli implementované s pomocou AI:

| Súbor | Metódy / sekcia | Detail |
|-------|-----------------|--------|
| [`src/Storage/JsonStorage.java`](./src/Storage/JsonStorage.java) | `appendField()`, `splitObjects()`, `readField()` | Pomocné metódy pre manuálnu prácu s JSON bez externých knižníc (escapovanie znakov, rozdelenie poľa JSON objektov s ohľadom na úvodzovky a hĺbku zátvoriek, čítanie polí) |
| [`src/Repository/JsonTradeRepository.java`](./src/Repository/JsonTradeRepository.java) | `toJson()`, `parseTrades()` | Serializácia zoznamu obchodov do JSON formátu a ich spätné načítanie do objektov `Trade` |
| [`src/Repository/JsonAccountRepository.java`](./src/Repository/JsonAccountRepository.java) | `toJson()`, `parseAccounts()` | Serializácia zoznamu účtov do JSON formátu a ich spätné načítanie do objektov `Account` |
| [`src/Service/StatisticsService.java`](./src/Service/StatisticsService.java) | `calculateProfitFactor()`, `calculateDashboardStatistics()` | Výpočet profit factoru vrátane okrajových prípadov (žiadne straty / prázdny zoznam) a agregácia metrík do DTO `DashboardStatistics` |

## Ostatné použitie AI v projekte

- **Kostra projektu z UML:** generovanie kostry súborov a štruktúry tried na základe UML diagramu (`UML.frip2`)
- **Licencia:** pomoc so správnym spísaním a formuláciou licencie (`LICENSE` a sekcia License v `README.md`)
- **Dokumentácia:** pomoc s prípravou, štruktúrou a znením `README.md` a tohto dokumentu (`AI_USAGE.md`)
- **Dopĺňanie kódu v editore:** priebežné generative fill / autocomplete návrhy (napr. Tab v editore)
- **Automatizované Git commity:** časť commitov (vrátane pushov a tagovania vydania) bola automaticky vykonaná AI agentom priamo pri úprave súborov označených úrovňou `AI:W` (frontend, dokumentácia, `.gitignore`) pod dohľadom autora
