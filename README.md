]633;E;echo '# Лаборатори №12: Загварт суурилсан тест ба мини model checker';8397e133-b722-498d-9b2c-b803c4a333d1]633;C# Лаборатори №12: Загварт суурилсан тест ба мини model checker

- Овог нэр: Д.Нурсолтан
- Оюутны код: В232270039

```
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-deb13u1-Debian)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-deb13u1-Debian, mixed mode, sharing)
[1mApache Maven 3.9.9[m
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.118+deb13-amd64", arch: "amd64", family: "unix"
```

## A. FSM диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, gumballs-- (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, gumballs=0 (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

## B. Шилжилтийн хүснэгт ба тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 0a | [*] | new(n) | n > 0 | IDLE | init_positiveGumballs_startsIdle |
| 0b | [*] | new(n) | n == 0 | SOLD_OUT | init_zeroGumballs_startsSoldOut |
| 1 | IDLE | insertCoin | - | READY | idle_insertCoin_goesToReady |
| 2 | IDLE | ejectCoin | - | IDLE | idle_ejectCoin_ignored |
| 3 | IDLE | turnCrank | - | IDLE | idle_turnCrank_ignored |
| 4 | IDLE | refill(n) | n > 0 | IDLE | idle_refill_addsGumballsStaysIdle |
| 5 | READY | insertCoin | - | READY | ready_insertCoin_rejectedStaysReady |
| 6 | READY | ejectCoin | - | IDLE | ready_ejectCoin_goesToIdle |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | ready_turnCrank_manyLeft_goesToIdle |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | ready_turnCrank_lastGumball_goesToSoldOut |
| 9 | READY | refill(n) | n > 0 | READY | ready_refill_addsGumballsStaysReady |
| 10 | SOLD_OUT | insertCoin | - | SOLD_OUT | soldOut_insertCoin_rejected |
| 11 | SOLD_OUT | ejectCoin | - | SOLD_OUT | soldOut_ejectCoin_ignored |
| 12 | SOLD_OUT | turnCrank | - | SOLD_OUT | soldOut_turnCrank_ignored |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | soldOut_refill_goesToIdle |
| - | дурын | refill(n) | n <= 0 | өөрчлөлтгүй (false) | refill_nonPositive_returnsFalseNoChange |

results/mvn-test-B.txt: [[1;34mINFO[m] [1;32mTests run: 16, Failures: 0, Errors: 0, Skipped: 0[m
]633;E;echo;8397e133-b722-498d-9b2c-b803c4a333d1]633;C

## C. Bounded model checker

`ExplorerTest.java` нь 4 event (`insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`), эхний бохь 0/1/3, гүн 0–5 хүртэл бүх дарааллыг шалгаж, I1–I3 инвариантыг дарааллын төгсгөлд шалгана. Гүнийг 0, 1, 2, … гэж өсгөж хайсан тул олдсон эхний зөрчил нь хамгийн богино.

Гаралт (`results/checker-bug.txt`):
## D. Алдааг засах ба дахин баталгаажуулах

Алдаа: `turnCrank()`-д сүүлчийн бохийг гаргаж SOLD_OUT болох салаанд `hasCoin = false` мартагдсан тул I3 зөрчигдсөн.

Засварын diff (`git diff Starter HEAD -- src/main`):

~~~diff
~~~

- Регресс тест улаан: `results/mvn-test-regression-red.txt` — [[1;31mERROR[m] [1;31mTests run: 17, Failures: 1, Errors: 0, Skipped: 0[m
- Checker засвартай: `results/checker-clean.txt` — Шалгасан нийт дараалал: 4095 (хоосон дараалал оруулсан; хоосонгүй: 4092), Зөрчилтэй дараалал: 0
- Бүх тест ногоон: `results/mvn-test-final.txt` — [[1;34mINFO[m] [1;32mTests run: 18, Failures: 0, Errors: 0, Skipped: 0[m

