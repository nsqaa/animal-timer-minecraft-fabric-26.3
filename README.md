# Animal Timer — Minecraft 26.3 / Fabric

Fabric mod that displays a compact timer above animals:

- **Рост** — над детёнышем, пока он взрослеет (`age < 0`).
- **Размножение** — над родителями, пока действует ванильная задержка после появления потомства (`age > 0`).

Таймер берёт значения из ванильного счётчика возраста. Мод не меняет скорость роста и не придумывает отдельную задержку. Время отображается как `мм:сс`, а при длительности больше часа — `ч:мм:сс`, из расчёта 20 игровых тиков в секунду.

Текст рисуется стандартным рендерером табличек Minecraft серым шрифтом. Если у животного есть собственное имя, таймеа добавляется к нему в одну строку, без второй таблички над ним.

## Build

Requirements: JDK 25, Fabric Loader 0.20.1, Fabric Loom 1.20.2, and Gradle 9.9.

```bash
gradle --no-daemon clean build
```

The mod JAR is created in `build/libs/animal-timer-1.0.0.jar`.

The GitHub Actions workflow at `.github/workflows/build.yml` builds the project on pushes to `main` and uploads the JAR as a workflow artifact.

## Multiplayer and timer behavior

The exact age counter is maintained by the server, so the common synchronization mixin must be present on both the server and every client. The name-tag rendering mixin runs only on the client. In single-player, both sides run in the same game installation.

The countdown follows Minecraft's entity-age ticks. It advances while the world simulation is ticking and pauses when the world is paused or an animal is not being ticked. This keeps the display aligned with vanilla growth and breeding cooldowns; it is not an offline wall-clock timer.
