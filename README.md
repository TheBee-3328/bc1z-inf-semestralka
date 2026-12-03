# TheBee Trading Journal

Semestrálna práca (1. ročník bakalárskeho študia; Zimný semester / informatika) — Trading Journal

## Štruktúra projektu

```
src/
├── Controller/     # UI vrstva (volá Service)
├── Service/        # business logika
├── Repository/     # rozhrania + JSON implementácie
├── Storage/        # práca so súbormi
├── Model/          # entity, enumy, DTO, filtre
└── Parser/         # CSV import (skeleton)
UML.frip2           # UMLFri2 class diagram
```

## Vrstvy (zdola nahor)

| Vrstva | Balík | Úloha |
|--------|--------|--------|
| Model | `Model` | dáta (`Trade`, `Account`, enumy, DTO) |
| Storage | `Storage` | čítanie/zápis JSON súborov |
| Repository | `Repository` | perzistencia (interface + JSON) |
| Service | `Service` | validácia, CRUD, výpočty |
| Controller | `Controller` | prepínanie pohľadov / volanie service |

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

### Statistics vetva

```
DashboardController / AnalyticsController
    └── StatisticsService
            ├── Trade (vstup: zoznam obchodov)
            └── DashboardStatistics (DTO výstup)
```

- počíta len `CLOSED` obchody
- `winRate` (v %), `profitFactor`, `netProfit`
- `calculateDashboardStatistics` - total/winning/losing, average win/loss, vyššie metriky

## Asociácie (stručne)

- **Controller → Service** — UI nepracuje priamo so súbormi
- **Service → Repository (interface)** — service nevie o JSON detailoch
- **Json*Repository → JsonStorage** — spoločné I/O
- **Json*Repository implements *Repository** — výmena úložiska bez zmeny service
- **Trade → Account** — cez `accountId` (kompozícia v UML)
- **AccountService → TradeRepository** — výpočet balance / cascade delete
- **StatisticsService → DashboardStatistics** — DTO so súhrnom štatistík
- **DashboardController / AnalyticsController → StatisticsService** — UI štatistiky (controllery ešte skeleton)

## Zostáva (backend skeleton)

- `DrawdownService`, `EquityPoint`
- `ImportService`, `CsvParser`
- UI / frontend — samostatný concern

## Verzia

`0.1.0` — trade + account backend (CRUD + JSON) + `StatisticsService` / `DashboardStatistics`

---

## AI Usage

Pri vývoji aktuálneho kódu (po túto verziu) boli použité AI nástroje. Toto **nie je** úplný zoznam pre budúce verzie — iba to, čo platí doteraz:

- generovanie kostry súborov / štruktúry tried z UML diagramu
- správne spísanie licencie (`LICENSE` + licencia v README)
- pomoc s prípravou a znením `README.md`
- generative fill / dopĺňanie kódu (napr. Tab v editore)

---

## License

This project is licensed under the **MIT License** with the **Commons Clause**.

- Forking, modification, self-hosting, and ordinary use: allowed  
- **Selling** the software, or paid hosting/services whose value derives substantially from this software: **not allowed**  
- This is **not** OSI Open Source (because of the Commons Clause)

Full license text: [`LICENSE`](./LICENSE)  
MIT: <https://opensource.org/licenses/MIT>  
Commons Clause: <https://commonsclause.com/>
