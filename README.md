# Лаборатори №12: Загварт суурилсан тест ба мини model checker

- Овог нэр: Д.Нурсолтан
- Оюутны код: В232270039

```
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-deb13u1-Debian)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-deb13u1-Debian, mixed mode, sharing)
Apache Maven 3.9.9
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

results/mvn-test-B.txt: [INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0

**Юуг баталсан бэ:** хүснэгтэд жагсаасан эх төлөв, үйл явдлын тохиолдлуудыг ажиллуулж, хүлээгдсэн буцаах утга, төлөв болон сонгосон талбаруудын (бохины тоо, гаргасан бохь) утгыг шалгасан. Ингэснээр эдгээр тодорхой нөхцөлд шилжилт загварын дагуу явагдаж байгааг батална. `refill`-ийн эерэг болон эерэг бус оролтын жишээнүүд мөн хамрагдсан.

**Юуг баталж чадахгүй вэ:** эдгээр тест бүх боломжит үйл явдлын дараалал, бохины тоо, оролтыг хамрахгүй бөгөөд шалгаагүй талбарын инвариантын зөрчлийг илрүүлэхгүй байж болно. Тухайлбал, сүүлчийн бохийг гаргасны дараа `SOLD_OUT` болсон ч `hasCoin` үнэн хэвээр үлдэх алдааг анхны 16 тест бариагүй. Иймээс тест амжилттай болсон нь зөвхөн шалгасан нөхцөл болон assertion-уудын зөвийг нотлохоос системд өөр алдаа байхгүйг бүрэн нотлохгүй. Дарааллын инвариантыг Хэсэг C-ийн bounded checker, уг алдааг регресс тестээр тусад нь шалгасан.


## C. Bounded model checker

`ExplorerTest.java` нь 4 event (`insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`), эхний бохь 0/1/3, гүн 0–5 хүртэл бүх дарааллыг шалгаж, I1–I3 инвариантыг дарааллын төгсгөлд шалгана. Гүнийг 0, 1, 2, … гэж өсгөж хайсан тул олдсон эхний зөрчил нь хамгийн богино.

Гаралт (`results/checker-bug.txt`):

```
Шалгасан нийт дараалал: 4095 (хоосон дараалал оруулсан; хоосонгүй: 4092)
Зөрчилтэй дараалал: 196
Хамгийн богино сөрөг жишээ: эхний бохь=1, дараалал=[insertCoin, turnCrank], зөрчигдсөн=[I3], гүн=2
```

**Хамгийн богино сөрөг жишээ:** эхний бохь = 1, дараалал = `insertCoin`, `turnCrank` (гүн 2). Зөрчигдсөн инвариант: I3 (`hasCoin == true <=> state == READY`). Сүүлчийн бохийг гаргасны дараа машин SOLD_OUT болсон боловч `hasCoin` нь `true` хэвээр үлдсэн.

**Хэсэг B яагаад алдсан бэ:** `ready_turnCrank_lastGumball_goesToSoldOut` тест яг энэ дарааллыг гүйцэтгэсэн. Гэвч тест зөвхөн очих төлөв, буцаах утга, gumballs, dispensed-ийг шалгасан, `hasCoin`-ийг шалгаагүй тул алдаа харагдаагүй. Checker нь I3 инвариантыг дарааллын төгсгөлд үргэлж шалгадаг тул алдааг олсон.

## D. Алдааг засах ба дахин баталгаажуулах

Алдаа: `turnCrank()`-д сүүлчийн бохийг гаргаж SOLD_OUT болох салаанд `hasCoin = false` мартагдсан тул I3 зөрчигдсөн.

Засварын diff (`git diff Starter HEAD -- src/main`):

~~~diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..4372a2e 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
~~~

- Регресс тест улаан: `results/mvn-test-regression-red.txt` — [ERROR] Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
- Checker засвартай: `results/checker-clean.txt` — Шалгасан нийт дараалал: 4095 (хоосон дараалал оруулсан; хоосонгүй: 4092), Зөрчилтэй дараалал: 0
- Бүх тест ногоон: `results/mvn-test-final.txt` — [INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0

**Дүгнэлт — гүн 5 хүртэл зөрчилгүй нь баталгаа мөн үү?** Энэ нь алдаа огт байхгүй гэсэн ерөнхий баталгаа биш; зөвхөн эхний бохь 0, 1, 3, заасан дөрвөн үйл явдал, гүн 0–5, мөн I1–I3 инвариантын хүрээнд нийт 4095 гүйцэтгэл зөрчилгүйг батална. Өөр эхний утга, `refill`-ийн өөр параметр, 5-аас урт дараалал, эсвэл шалгаагүй шинжид алдаа байж болох тул энэ үр дүн нь хязгаарлагдмал хамрах хүрээтэй баталгаажуулалт юм.

## Ерөнхий дүгнэлт

Загвараас гаргасан шилжилтийн тестүүд FSM-ийн заасан төлөв–үйл явдлын шилжилтүүдийг шалгаж, үйлдэл болон хүлээгдсэн үр дүн зөв эсэхийг батална. Гэхдээ тэд зөвхөн сонгосон эхлэл, шилжилт, assertion-уудаа шалгадаг тул бүх үйл явдлын дараалал болон шалгаагүй инвариантыг батлахгүй. Инвариант шалгалт нь төлөвийн алхмуудын дараа машин үргэлж хангах ёстой нөхцөлүүдийг шалгаж, зөрчвөл түүнийг үүсгэсэн сөрөг жишээний дарааллыг олно. Энэ лабораторийн bounded checker заасан эхний бохь, дөрвөн үйл явдал, 0–5 гүний бүх дараалал дээр I1–I3-ыг шалгасан ч хязгаараас гадуурх тохиолдлыг хамрахгүй. Иймээс шилжилтийн тест нь тодорхой үйлдлийн зан үйлийг шалгахад, инвариантын хайлт нь олон алхмын явцад ерөнхий нөхцөл алдагдах эсэхийг олоход тусалж, хоёр арга бие биеэ нөхдөг. TLA+ нь системийн төлөв, үйлдэл, инвариантыг формал спецификацаар илэрхийлж, TLC зэрэг model checker-ээр боломжит төлөвийн орон зайг системтэй шалгах боломж олгодог. Ингэснээр лабораторийн жижиг, тогтмол хүрээтэй Java checker-ийг олон төлөв, үйл явдал, зэрэгцээ ажиллагаатай системд өргөжүүлэн шалгах ажлыг илүү зохион байгуулалттай болгоно.

