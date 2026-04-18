# Практическая работа по теме Intent

*Внутри разделов вы встретите практические задания. Они не являются обязательными для выполнения и предназначены в первую очередь для самостоятельной проверки понимания материала. При этом при защите работ преподаватель может использовать эти задания как основу для устных вопросов или для обсуждения, чтобы убедиться, что ключевые концепции усвоены.*

**Особое внимание следует уделить итоговому практическому заданию в конце методички (создание приложения с использованием нескольких Intent). Это задание является обязательным.**

---

## Раздел 1. Что такое Intent?

### 1.1 Аналогия из жизни

Представьте, что вы пишете коллегам записку: *«Мне нужно распечатать этот документ»*. Вы не указываете, кто именно это сделает — просто формулируете запрос, и кто-то берется за него.

Именно так работает Intent (намерение) в Android.

**Intent** — это объект-сообщение, который позволяет запросить действие у другого компонента приложения или у другого приложения на устройстве.

### 1.2 Три основных сценария использования

**Запуск Activity (экрана)**

Activity — это один экран в приложении. Например, экран входа в систему, экран профиля, экран настроек. Чтобы перейти на новый экран, вы создаете Intent и передаете его в `startActivity()`.

```kotlin
val intent = Intent(this, SettingsActivity::class.java)
startActivity(intent)
```

**Запуск Service (фонового сервиса)**

Service — компонент, работающий в фоне без интерфейса. Например, загрузка файла или воспроизведение музыки. Вы передаете Intent в `startService()` или используете JobScheduler (Android 5.0+).

```kotlin
val intent = Intent(this, DownloadService::class.java)
intent.data = Uri.parse("https://example.com/file.zip")
startService(intent)
```

**Отправка широковещательного сообщения (Broadcast)**

Broadcast — сообщение, которое могут получить сразу все приложения. Система сама отправляет такие сообщения (например, «батарея разряжается», «устройство подключено к зарядке»). Вы тоже можете отправлять такие сообщения через `sendBroadcast()`.

```kotlin
val intent = Intent("com.example.MY_ACTION")
sendBroadcast(intent)
```

### 1.3 Взгляд пользователя

Пользователь нажимает кнопку «Поделиться фото» в вашем приложении. На экране появляется список: «WhatsApp», «Telegram», «Gmail», «Сохранить в Google Фото». Пользователь выбирает Telegram.

Что произошло «под капотом»? Ваше приложение создало Intent типа «поделиться изображением», и система Android нашла все приложения, способные обработать такой Intent, — и показала список. Это не ваша логика и не логика Telegram — это работа операционной системы.

> **Практическое задание**
> Откройте любое Android-приложение на своем телефоне (например, галерею) и нажмите «Поделиться» на любой фотографии. Получается, что все эти приложения сообщили операционной системе, чтобы попасть в этот список?

---

## Раздел 2. Явные и неявные Intent

### 2.1 Явный Intent (Explicit Intent)

Явный Intent точно указывает, какой компонент должен получить сообщение. Вы указываете имя класса напрямую.

```kotlin
// Kotlin
val intent = Intent(this, ProfileActivity::class.java)
startActivity(intent)
```

**Когда использовать:** Когда вы открываете экраны внутри своего приложения. Вы знаете точные имена классов, поэтому используете явный Intent.

> **Важно:** Для запуска сервисов всегда используйте явный Intent. Неявный Intent для Service — угроза безопасности: вы не можете знать, какой именно сервис откликнется. Начиная с Android 5.0 система выбросит исключение, если вы попытаетесь запустить сервис неявным Intent.

### 2.2 Неявный Intent (Implicit Intent)

Неявный Intent не называет конкретный компонент. Вместо этого он описывает **действие**, которое нужно выполнить. Система сама находит подходящее приложение.

```kotlin
// Kotlin - открыть веб-страницу
val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"))
startActivity(intent)
```

**Когда использовать:** Когда вам нужно, чтобы другое приложение выполнило действие: показать адрес на карте, открыть веб-страницу, сделать фото, отправить email.

### 2.3 Как система выбирает приложение

Когда вы отправляете неявный Intent, Android проверяет все установленные приложения:

1. Если подходит только одно приложение → оно открывается сразу
2. Если подходит несколько → показывается диалог выбора
3. Если не подходит ни одно → возникает исключение `ActivityNotFoundException`

> **Типичная ошибка:** Не обрабатывать случай, когда подходящего приложения нет. Ваше приложение упадет с крашем.
>
> **Правильный подход** — всегда проверяйте:

```kotlin
// Kotlin
val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"))

if (intent.resolveActivity(packageManager) != null) {
    startActivity(intent)
} else {
    // Обработайте ситуацию: покажите сообщение пользователю
    Toast.makeText(this, "Нет подходящего приложения", Toast.LENGTH_SHORT).show()
}
```

### 2.4 Взгляд пользователя

**Сценарий 1 (Явный Intent):** Пользователь нажимает «Настройки» в вашем приложении. Открывается ваш экран настроек. Здесь не важно, что установлено на телефоне — вы точно знаете, какой экран открыть.

**Сценарий 2 (Неявный Intent):** Пользователь нажимает «Открыть в картах» в вашем приложении-справочнике ресторанов. У него на телефоне могут быть Google Maps, Яндекс.Карты, 2GIS. Появляется диалог выбора — пусть пользователь сам решит, какое приложение использовать.

> **Практическое задание**
> Определите, какой тип Intent (явный или неявный) подойдет для каждого случая:
> 1. Переход с экрана регистрации на главный экран вашего приложения
> 2. Открытие сайта поддержки в браузере
> 3. Переход в раздел «Избранное» вашего приложения
> 4. Звонок по номеру телефона из приложения
> 5. Открытие экрана редактирования профиля в вашем приложении

---

## Раздел 3. Структура объекта Intent

### 3.1 Из чего состоит Intent

Объект Intent — это контейнер с несколькими полями. Рассмотрим каждое.

**Имя компонента (Component Name)**

Обязательно только для явных Intent. Это полное имя класса, который должен получить Intent.

```kotlin
// Устанавливается через конструктор:
val intent = Intent(this, TargetActivity::class.java)

// Или через метод:
intent.setClass(this, TargetActivity::class.java)
```

**Действие (Action)**

Строка, описывающая, что нужно сделать. Android предоставляет стандартный набор действий, но вы можете задать свое.

```kotlin
// Стандартные действия для Android:
Intent.ACTION_VIEW    // Просмотр данных
Intent.ACTION_SEND    // Поделиться данными
Intent.ACTION_EDIT    // Редактировать
Intent.ACTION_PICK    // Выбрать из списка

// Свое действие (обязательно используйте имя пакета как префикс):
const val ACTION_TIMETRAVEL = "com.example.action.TIMETRAVEL"
```

**Данные (Data)**

URL-адрес данных, с которыми нужно работать. Определяет, над чем выполняется действие.

```kotlin
// Открыть веб-страницу:
intent.data = Uri.parse("https://example.com")

// Показать адрес на карте:
intent.data = Uri.parse("geo:55.7558,37.6173")

// Позвонить:
intent.data = Uri.parse("tel:+79001234567")
```

> **Важно:** Когда вы задаете и URI, и MIME-тип, используйте метод `setDataAndType()`. Если дать `setData()` и `setType()` по отдельности, они будут обнулять друг друга.

**Категория (Category)**

Дополнительная информация о том, каким должен быть компонент-получатель.

```kotlin
Intent.CATEGORY_BROWSABLE      // Может быть запущен из браузера
Intent.CATEGORY_LAUNCHER       // Является точкой входа в приложение (показывается в списке приложений)
Intent.CATEGORY_DEFAULT        // Стандартная категория для неявных Intent
```

**Дополнительные данные (Extras)**

Пары «ключ-значение» для передачи произвольных данных. Аналог аргументов функции.

```kotlin
// Передача данных
val intent = Intent(this, DetailActivity::class.java)
intent.putExtra("USER_ID", 142)
intent.putExtra("USER_NAME", "Иван")
intent.putExtra("IS_ADMIN", false)
startActivity(intent)

// Получение данных в принимающей Activity
val userName = intent.getStringExtra("USER_NAME")
val userId = intent.getIntExtra("USER_ID", 0)  // 0 - значение по умолчанию
val isAdmin = intent.getBooleanExtra("IS_ADMIN", false)
```

> **Соглашение об именовании:** Если вы определяете свои ключи для extras, используйте имя пакета как префикс:
> `const val EXTRA_USER_ID = "com.example.EXTRA_USER_ID"`

**Флаги (Flags)**

Управляют поведением при запуске Activity (например, стеком экранов).

```kotlin
// Очистить стек экранов и создать новый
intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

// Не создавать новый экземпляр, если он уже существует
intent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
```

### 3.2 Взгляд пользователя

Пользователь получает push-уведомление: «Ваш заказ №12345 доставлен». Нажимает на него. Открывается экран деталей заказа, где сразу видна информация именно о заказе №12345 — не главный экран, не список заказов.

Как это реализовано? Intent с явным указанием `OrderDetailActivity` и extra: `"ORDER_ID" = 12345`. Когда `OrderDetailActivity` открылся, он прочитал это значение и загрузил нужные данные.

---

## Раздел 4. Intent Filter — как приложение объявляет свои возможности

### 4.1 Что такое Intent Filter

До сих пор мы говорили о том, как **отправить** Intent. Теперь — о том, как **принять**.

**Intent Filter** — это объявление в `AndroidManifest.xml`, которое сообщает системе: «Мой компонент умеет обрабатывать Intent с такими характеристиками».

Когда вы отправляете неявный Intent, Android сравнивает его с Intent Filter всех установленных приложений. Нашел совпадение → компонент может обработать Intent.

### 4.2 Структура Intent Filter

Intent Filter описывается тремя элементами:

- `<action>` — какое действие поддерживается
- `<data>` — какой тип данных и URI принимается
- `<category>` — к какой категории относится компонент

```xml
<!-- AndroidManifest.xml -->
<activity 
    android:name=".ShareActivity"
    android:exported="false">
    <intent-filter>
        <action android:name="android.intent.action.SEND"/>
        <category android:name="android.intent.category.DEFAULT"/>
        <data android:mimeType="text/plain"/>
    </intent-filter>
</activity>
```

Этот код означает: «ShareActivity умеет принимать Intent с действием SEND и текстовыми данными».

### 4.3 Правила сопоставления

Intent проходит три проверки. Если хотя бы одна провалена — Intent не передается компоненту.

**Проверка действия (Action test):**
- Intent должен содержать одно из действий, указанных в фильтре
- Если Intent не содержит действие, но фильтр содержит хотя бы одно — проверка пройдена
- Если фильтр не содержит ни одного действия — ни один Intent не пройдет

**Проверка категории (Category test):**
- Каждая категория Intent должна присутствовать в фильтре
- Фильтр может содержать больше категорий, чем Intent — это допустимо
- Intent без категории всегда проходит проверку

> **Важно:** Android автоматически добавляет `CATEGORY_DEFAULT` к любому неявному Intent, переданному в `startActivity()`. Поэтому если вы хотите, чтобы ваша Activity могла получать неявные Intent, вы обязаны включить `CATEGORY_DEFAULT` в Intent Filter.

**Проверка данных (Data test):**

Проверяются URI и MIME-тип. Правила довольно мягкие:
- Если фильтр задает только MIME-тип, Intent должен содержать этот тип (без URI)
- Если фильтр задает только схему URI, Intent может содержать любой URI с этой схемой
- Если фильтр задает и URI, и MIME-тип, оба должны совпасть

### 4.4 Главная точка входа в приложение

Особый Intent Filter, который делает Activity иконкой запуска приложения:

```xml
<activity 
    android:name=".MainActivity"
    android:exported="true">
    <intent-filter>
        <!-- Это главная точка входа -->
        <action android:name="android.intent.action.MAIN"/>
        <!-- Отображается в лаунчере -->
        <category android:name="android.intent.category.LAUNCHER"/>
    </intent-filter>
</activity>
```

Эта пара `ACTION_MAIN` + `CATEGORY_LAUNCHER` должна быть ровно у одной Activity в вашем приложении.

### 4.5 Атрибут android:exported — важный с Android 12

Начиная с Android 12 (API 31), если у компонента есть Intent Filter, атрибут `android:exported` обязателен. Без него приложение не установится.

```xml
<!-- Доступен другим приложениям: -->
<activity 
    android:name=".ShareActivity"
    android:exported="true">

<!-- Доступен только внутри вашего приложения: -->
<activity 
    android:name=".InternalActivity"
    android:exported="false">
```

> **Правило:** Если Activity должна получать неявные Intent от других приложений — `exported="true"`. В остальных случаях — `exported="false"`.

### 4.6 Взгляд пользователя

Пользователь получил ссылку в мессенджере: `https://myapp.example.com/product/42`. Нажал на нее. Вместо браузера открылось ваше приложение прямо на странице товара №42.

Как это работает? В манифесте вашего приложения есть Intent Filter, объявляющий: «Мы умеем обрабатывать ссылки на домен myapp.example.com». Android увидел эту ссылку и понял, что ваше приложение может ее открыть.

Это называется **Deep Links** — технология, которая строится именно на механизме Intent Filter.

---

## Раздел 5. Практические примеры распространённых Intent

### 5.1 Открытие веб-страницы

```kotlin
fun openWebPage(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    }
}

// Использование:
openWebPage("https://developer.android.com")
```

### 5.2 Звонок по номеру телефона

```kotlin
fun callPhoneNumber(phoneNumber: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    }
}

// Использование:
callPhoneNumber("+79001234567")
```

> `ACTION_DIAL` открывает набор номера, но не звонит автоматически — пользователь сам нажмет кнопку вызова. Для автоматического звонка нужен `ACTION_CALL` + разрешение `CALL_PHONE`, что требует дополнительного согласия пользователя.

### 5.3 Отправка email

```kotlin
fun sendEmail(address: String, subject: String, body: String) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")  // Только email-приложения обрабатывают эту схему
        putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    }
}

// Использование:
sendEmail("support@example.com", "Обращение в поддержку", "Добрый день,\n")
```

### 5.4 Поделиться текстом

```kotlin
fun shareText(text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    // createChooser всегда показывает диалог выбора приложения
    // (даже если у пользователя выбрано приложение по умолчанию)
    val chooser = Intent.createChooser(sendIntent, "Поделиться через...")
    startActivity(chooser)
}

// Использование:
shareText("Посмотри это приложение: https://play.google.com/...")
```

### 5.5 Показать адрес на карте

```kotlin
fun showOnMap(latitude: Double, longitude: Double, label: String) {
    val geoUri = Uri.parse("geo:0,0?q=$latitude,$longitude($label)")
    val intent = Intent(Intent.ACTION_VIEW, geoUri)
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    }
}

// Использование:
showOnMap(55.7558, 37.6173, "Кремль")
```

### 5.6 Сделать фото с помощью камеры

```kotlin
private val REQUEST_IMAGE_CAPTURE = 1

fun takePicture() {
    val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
    try {
        startActivityForResult(intent, REQUEST_IMAGE_CAPTURE)
    } catch (e: ActivityNotFoundException) {
        // На устройстве нет камеры или приложения камеры
        Toast.makeText(this, "Камера недоступна", Toast.LENGTH_SHORT).show()
    }
}

// Обработка результата
override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    super.onActivityResult(requestCode, resultCode, data)
    if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
        val thumbnail = data?.extras?.get("data") as? Bitmap
        // thumbnail - уменьшенная копия фотографии
        imageView.setImageBitmap(thumbnail)
    }
}
```

### 5.7 Установить будильник

```kotlin
fun setAlarm(hour: Int, minute: Int, message: String) {
    val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
        putExtra(AlarmClock.EXTRA_HOUR, hour)
        putExtra(AlarmClock.EXTRA_MINUTES, minute)
        putExtra(AlarmClock.EXTRA_MESSAGE, message)
    }
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    }
}

// Использование:
setAlarm(7, 30, "Время вставать!")
```

> Не забудьте добавить разрешение в AndroidManifest.xml:
> `<uses-permission android:name="com.android.alarm.permission.SET_ALARM"/>`

### 5.8 Добавить событие в календарь

```kotlin
fun addCalendarEvent(title: String, location: String, beginMillis: Long, endMillis: Long) {
    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(Events.TITLE, title)
        putExtra(Events.EVENT_LOCATION, location)
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, beginMillis)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
    }
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    }
}
```

---

## Раздел 6. PendingIntent

### 6.1 Зачем нужен PendingIntent

Обычный Intent выполняется немедленно: вы вызвали `startActivity(intent)`, и Activity запустилась прямо сейчас.

Но что, если нужно, чтобы Intent выполнился позже, или чтобы его выполнило другое приложение?

**PendingIntent** — это обертка вокруг Intent. Он позволяет передать другому приложению право выполнить Intent от имени вашего приложения, в нужный момент времени.

### 6.2 Основные сценарии использования

**Уведомления (Notifications)**

Пользователь нажимает на уведомление — открывается нужный экран. Система Android получает PendingIntent заранее и выполняет его, когда пользователь нажмет.

```kotlin
// Создаем Intent для открытия OrderDetailActivity
val intent = Intent(this, OrderDetailActivity::class.java).apply {
    putExtra("ORDER_ID", orderId)
}

// Оборачиваем в PendingIntent
val pendingIntent = PendingIntent.getActivity(
    this,
    0,              // requestCode
    intent,
    PendingIntent.FLAG_IMMUTABLE  // обязательно с Android 12
)

// Используем в уведомлении
val notification = NotificationCompat.Builder(this, CHANNEL_ID)
    .setContentTitle("Заказ доставлен")
    .setContentText("Ваш заказ #$orderId доставлен")
    .setContentIntent(pendingIntent)  // Вот здесь
    .setAutoCancel(true)
    .build()
```

**Планировщик задач (AlarmManager)**

```kotlin
// Выполнить задачу через 1 час
val alarmIntent = Intent(this, ReminderReceiver::class.java)
val pendingIntent = PendingIntent.getBroadcast(
    this, 0, alarmIntent, PendingIntent.FLAG_IMMUTABLE
)

val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
alarmManager.set(
    AlarmManager.RTC_WAKEUP,
    System.currentTimeMillis() + 60 * 60 * 1000,  // через 1 час
    pendingIntent
)
```

**Виджеты рабочего стола (App Widgets)**

Нажатие на виджет открывает приложение:

```kotlin
val intent = Intent(this, MainActivity::class.java)
val pendingIntent = PendingIntent.getActivity(
    this, 0, intent, PendingIntent.FLAG_IMMUTABLE
)

val views = RemoteViews(packageName, R.layout.widget_layout)
views.setOnClickPendingIntent(R.id.widget_button, pendingIntent)
```

### 6.3 Флаги мутабельности (Android 12+)

С Android 12 вы обязаны указать один из двух флагов:

- `FLAG_IMMUTABLE` — PendingIntent нельзя изменить. Используйте по умолчанию.
- `FLAG_MUTABLE` — PendingIntent можно изменить. Нужен только в особых случаях (например, inline-ответы в уведомлениях).

```kotlin
// Рекомендуется (почти всегда):
PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

// Только если нужна мутабельность:
PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_MUTABLE)
```

### 6.4 Типы PendingIntent

```kotlin
// Для запуска Activity
PendingIntent.getActivity(context, requestCode, intent, flags)

// Для запуска Service
PendingIntent.getService(context, requestCode, intent, flags)

// Для отправки Broadcast
PendingIntent.getBroadcast(context, requestCode, intent, flags)
```

### 6.5 Взгляд пользователя

Пользователь заказывает пиццу через приложение. Закрывает приложение. Через 30 минут в статус-баре появляется уведомление: «Ваша пицца уже едет!». Нажимает на него. Открывается экран отслеживания заказа.

Как это работает? Когда заказ был принят, приложение создало PendingIntent, ведущий на экран отслеживания. Этот PendingIntent был передан системе Android через уведомление. Когда пользователь нажал — система сама вызвала Intent. Приложение при этом могло не работать в фоне.

---

## Раздел 7. Безопасность при работе с Intent

### 7.1 Не экспортируйте компоненты без необходимости

Если Activity, Service или BroadcastReceiver не должны вызываться из других приложений, установите `android:exported="false"`.

```xml
<!-- Неправильно - открыто для всех приложений без причины: -->
<activity 
    android:name=".PaymentActivity"
    android:exported="true"/>

<!-- Правильно - только ваше приложение может открыть этот экран: -->
<activity 
    android:name=".PaymentActivity"
    android:exported="false"/>
```

### 7.2 Проблема вложенных Intent

Android 12 ввел проверку на небезопасный запуск вложенных Intent. Если вы получили Intent с вложенным Intent в extras, и сразу запускаете этот вложенный Intent — это нарушение безопасности.

**Рекомендации:**
- Не передавайте Intent внутри Intent без необходимости
- Используйте PendingIntent вместо Intent в качестве extras
- Копируйте только нужные extras, проверяя их содержимое

### 7.3 Всегда используйте явный Intent для Service

```kotlin
// Неправильно - неявный Intent для Service:
val intent = Intent("com.example.action.DOWNLOAD")
startService(intent)  // Что за сервис откликнется? Неизвестно!

// Правильно - явный Intent:
val intent = Intent(this, DownloadService::class.java)
startService(intent)
```

> **Практическое задание**
> Проверьте следующий код. Найдите и исправьте проблемы безопасности:
>
> ```kotlin
> // Фрагмент 1
> val intent = Intent("com.example.UPLOAD_DATA")
> startService(intent)
>
> // Фрагмент 2
> val intent = Intent(this, ProfileActivity::class.java)
> val innerIntent = getIntent().getParcelableExtra<Intent>("nested_intent")
> intent.putExtra("to_execute", innerIntent)
> startActivity(intent)
> ```

---

## Раздел 8. Диагностика и отладка

### 8.1 Что делать, если Intent не работает

**Шаг 1:** Убедитесь, что `resolveActivity()` возвращает не null. Если null — нет приложения для обработки.

**Шаг 2:** Проверьте Intent Filter в манифесте. Все три элемента (action, category, data) должны совпадать.

**Шаг 3:** Проверьте `android:exported`. Если компонент должен получать Intent извне — `exported="true"`.

**Шаг 4:** Для Android 12+ убедитесь, что `android:exported` явно указан.

### 8.2 StrictMode для обнаружения небезопасных Intent

Включите в период разработки:

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    // Только в DEBUG-сборках!
    if (BuildConfig.DEBUG) {
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectUnsafeIntentLaunch()
                .penaltyLog()
                .build()
        )
    }
    super.onCreate(savedInstanceState)
}
```

При нарушении в Logcat появится предупреждение с подробным описанием проблемы.

---

## Раздел 9. Использование Intent в Jetpack Compose

### 9.1 Почему this не работает в Composable

В традиционном подходе Intent создается так:

```kotlin
val intent = Intent(this, SettingsActivity::class.java)
startActivity(intent)
```

Здесь `this` — это Activity, которая одновременно является и `Context`, и точкой входа для `startActivity()`.

В Composable-функции нет `this`. Composable — это просто функция, она не наследует никакой класс. Поэтому нужен другой способ получить контекст и запустить Intent.

### 9.2 Получение контекста через LocalContext

Jetpack Compose предоставляет механизм `CompositionLocal` для передачи данных вниз по дереву компонентов без явной передачи параметров. `LocalContext` — один из встроенных провайдеров, который дает доступ к текущему `Context`.

```kotlin
@Composable
fun MyScreen() {
    val context = LocalContext.current
    // context - это Activity или другой Context, в котором запущен Composable
}
```

> **Важно:** `LocalContext.current` возвращает `Context`, но не обязательно `Activity`. Если вам нужна именно `Activity` (например, для `startActivityForResult`), используйте приведение типа:
>
> ```kotlin
> val context = LocalContext.current
> val activity = context as? Activity
> ```
>
> Однако для большинства задач с Intent хватает обычного `Context`.

### 9.3 Запуск Intent — базовый паттерн

```kotlin
@Composable
fun OpenWebPageButton() {
    val context = LocalContext.current
    
    Button(onClick = {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com"))
        context.startActivity(intent)
    }) {
        Text("Открыть документацию")
    }
}
```

Обратите внимание: `startActivity()` вызывается не напрямую, а через `context`. Это полный эквивалент вызова `startActivity()` из Activity.

### 9.4 Вынос логики из Composable — правильный подход

Бизнес-логику (создание и запуск Intent) не рекомендуется писать прямо внутри `onClick`. Правильно выносить ее в отдельные функции или во ViewModel.

**Вариант 1 — вспомогательные функции (простые случаи):**

```kotlin
// Отдельные функции, не зависящие от Compose
fun openWebPage(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "Нет браузера", Toast.LENGTH_SHORT).show()
    }
}

fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(intent, "Поделиться через...")
    context.startActivity(chooser)
}

@Composable
fun ArticleScreen(article: Article) {
    val context = LocalContext.current
    
    Column {
        Text(article.title)
        Row {
            Button(onClick = { openWebPage(context, article.url) }) {
                Text("Читать")
            }
            Button(onClick = { shareText(context, article.url) }) {
                Text("Поделиться")
            }
        }
    }
}
```

**Вариант 2 — использование ViewModel** (в данном уроке рассматривать не будем)

---

## Итоговое практическое задание

Создайте приложение «Контактная книга» с одним экраном. На экране должны быть кнопки:

1. **«Позвонить»** — открывает набор номера +7 (495) 123-45-67
2. **«Написать email»** — открывает приложение почты с заполненным адресом `contact@example.com` и темой «Обращение»
3. **«Показать офис на карте»** — открывает карту с координатами 55.7558, 37.6173 и меткой «Наш офис»
4. **«Поделиться контактом»** — открывает диалог выбора приложения для отправки текста «Контакт: +7 (495) 123-45-67, contact@example.com»

**Требования:**
- Обработайте случай, когда подходящего приложения нет (показывать Toast)
- Используйте `Intent.createChooser` для кнопки «Поделиться»
- Убедитесь, что все компоненты корректно помечены `android:exported`
- Интерфейс должен быть удобным и привлекательным для использования (размер кнопок, отступы, расположение кнопок на экране)

---

## Примерные вопросы к защите

1. В чем разница между явным и неявным Intent?
2. Когда нужно использовать `Intent.createChooser()`?
3. Почему нельзя использовать неявный Intent для запуска Service?
4. Что произойдет, если вызвать `setData()` и `setType()` по отдельности, а не через `setDataAndType()`?
5. Зачем нужен PendingIntent? Чем он отличается от обычного Intent?
6. Что означает `android:exported="true"` и когда это значение нужно использовать?
7. Почему с Android 12 обязателен атрибут `android:exported` при наличии Intent Filter?
8. Какую категорию обязательно нужно добавить в Intent Filter, если Activity должна принимать неявные Intent?