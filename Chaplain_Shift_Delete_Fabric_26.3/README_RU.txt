THE CHAPLAIN: APOSTLE OF RUIN — EXPANDED SOURCE
Minecraft Java 26.3 | Fabric | Java 25

ЧТО ЕСТЬ В ЭТОЙ ВЕРСИИ

1) Три отдельных предмета:
   - Клинок Апостола (apostle_blade): ПКМ — Apostle Strike.
   - Печать Святого Суда (holy_seal): ПКМ — Holy Judgment.
   - Чёрная Проповедь (black_sermon): ПКМ по живой цели — Black Sermon.

2) Атаки рассчитываются на сервере:
   - Apostle Strike: 8 HP, направленный сектор до 5 блоков, отбрасывание,
     частицы End Rod / Electric Spark / Crit и звук sweep.
   - Holy Judgment: 6 HP, область радиусом 4.5 блока перед игроком,
     отбрасывание, частицы и звук Warden Sonic Boom.
   - Black Sermon: 11 HP по выбранной живой цели, отбрасывание,
     частицы и звук Warden Sonic Boom.
   - Перезарядка каждого предмета: 100 тиков (5 секунд).
   - Союзные существа и сам игрок исключены из атак.

3) Модель персонажа:
   - models_blockbench/Chaplain.bbmodel — редактируемый проект Blockbench.
   - models_blockbench/chaplain_model.json — геометрия, кости и клипы анимаций.
   - Текстура 64x64 лежит в src/main/resources/assets/chaplain_shift_delete/textures/entity/chaplain.png.
   - Кости: root, head, left_arm, right_arm, staff.
   - Клипы: idle, apostle_strike, holy_judgment, black_sermon.

ВАЖНО О МОДЕЛИ И АНИМАЦИЯХ
Blockbench-модель и клипы анимаций приложены как редактируемые исходные ассеты.
В этой сборке они ЕЩЁ НЕ зарегистрированы как внутриигровая сущность/NPC и
не подключены к рендереру Minecraft. Для этого потребуется отдельный этап:
регистрация EntityType, EntityRenderer/ModelLayer и клиентское воспроизведение
анимаций. Текущие три боевые способности уже реализованы как предметы.

УСТАНОВКА / СБОРКА
1. Распаковать архив.
2. Открыть корневую папку проекта (там, где build.gradle).
3. Использовать Java 25 и Gradle Wrapper совместимой версии.
4. Выполнить: ./gradlew build (Windows: gradlew.bat build).
5. JAR должен появиться в build/libs.
6. Для мультиплеера установить мод и на сервер, и на клиент каждого игрока.

ПРЕДУПРЕЖДЕНИЕ
Исходники подготовлены под заявленные версии Minecraft/Fabric, но в этой среде
нет Java 25 и не удалось выполнить Gradle-сборку. Поэтому JAR не приложен и
совместимость кода ещё должна быть подтверждена GitHub Actions.
